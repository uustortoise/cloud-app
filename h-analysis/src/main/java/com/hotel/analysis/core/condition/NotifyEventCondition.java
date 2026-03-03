package com.hotel.analysis.core.condition;

import com.hotel.analysis.core.cache.window.EmptyWindow;
import com.hotel.analysis.core.cache.window.IWindow;
import com.hotel.analysis.core.cache.window.IWindowProvider;
import com.hotel.analysis.core.cache.window.StatWindowFactory;
import com.hotel.analysis.core.condition.base.ICondition;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NotifyEventCondition extends CompareCondition implements IWindowProvider {

    private int sensorType;
    private int locationType;
    private int offset;
    private IWindow window = EmptyWindow.INSTANCE;

    public NotifyEventCondition(int sensorType, int locationType, CompareType compareType, Operator operator,
                                float thresholdLow, float thresholdHigh, int offset) {
        super(compareType, operator, thresholdLow, thresholdHigh);
        this.sensorType = sensorType;
        this.locationType = locationType;
        this.offset = offset;
    }

    @Override
    public IWindow create(StatWindowFactory factory, Map<String, Object> options) {
        window = factory.createWindows(offset, compareType, options);
        return window;
    }

    @Override
    public void addWindowValue(long time, int sensorType, float value) {
        if (sensorType == this.sensorType) {
            window.add(time, value);
        }
    }

    @Override
    public int getWindowSize() {
        return offset;
    }

    public boolean evaluateCurrentMinute(long ts) {
        double currentValue;
        if (compareType == CompareType.AVG_PERCENT) {
            double now = window.getPendingValue(ts).orElse(Double.NaN);
            double avg = window.getWindowValue(ts, true).orElse(Double.NaN);
            if (Double.isNaN(now) || Double.isNaN(avg) || avg == 0) {
                return false;
            }
            currentValue = now / avg;
        } else {
            currentValue = window.getWindowValue(ts, true).orElse(0f);
        }
        return !Float.isNaN(matches((float) currentValue));
    }

}