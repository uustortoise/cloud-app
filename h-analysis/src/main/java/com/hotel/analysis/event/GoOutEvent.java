package com.hotel.analysis.event;

import com.hotel.analysis.core.condition.special.BasicSpecialCondition;
import com.hotel.analysis.core.condition.special.LocationSpecialCondition;
import com.hotel.analysis.core.rule.SpecialEventRule;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Deprecated
public class GoOutEvent extends SpecialEventRule {

    public GoOutEvent() {
        super(SpecialEventType.GO_OUT.getCode());

        //开始判断
        BasicSpecialCondition startCondition = new BasicSpecialCondition();
        HashSet<Integer> preLocation = new HashSet<>();
        preLocation.add(RoomType.LIVING_ROOM.getCode());
        LocationSpecialCondition preLocationCondition = new LocationSpecialCondition(preLocation);
        startCondition.setPreLocationType(preLocationCondition);

        HashSet<Integer> startLocation = new HashSet<>();
        startLocation.add(RoomType.NONE.getCode());
        LocationSpecialCondition startLocationCondition = new LocationSpecialCondition(startLocation);
        startCondition.setDurationLocationType(startLocationCondition);

        startCondition.setMinActiveDuration(15);
        addStartCondition(startCondition);

        //结束判断
        BasicSpecialCondition endCondition = new BasicSpecialCondition();
        HashSet<Integer> endLocation = new HashSet<>();
        endLocation.add(RoomType.LIVING_ROOM.getCode());
        LocationSpecialCondition endLocationCondition = new LocationSpecialCondition(endLocation);
        endCondition.setPreLocationType(endLocationCondition);

        endCondition.setMinActiveDuration(1);
        addEndCondition(endCondition);

    }

}
