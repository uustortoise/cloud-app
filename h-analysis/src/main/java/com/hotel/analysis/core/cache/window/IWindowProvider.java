package com.hotel.analysis.core.cache.window;

import java.util.Map;

public interface IWindowProvider {
    IWindow create(StatWindowFactory factory, Map<String, Object> options);

    void addWindowValue(long time, int sensorType, float value);

    IWindow getWindow();

    void setWindow(IWindow window);

    int getWindowSize();
}
