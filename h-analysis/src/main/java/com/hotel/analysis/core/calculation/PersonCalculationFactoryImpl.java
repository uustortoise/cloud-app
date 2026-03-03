package com.hotel.analysis.core.calculation;

import org.springframework.stereotype.Component;

@Component
public class PersonCalculationFactoryImpl implements PersonCalculationFactory {
    @Override
    public BasePersonCalculation buildCalculation(int age, float roomSize) {
        if (age >= 71 && age <= 80) {
            new PersonCalculationAge71(age, roomSize);
        } else if (age >= 81) {
            new PersonCalculationAge81(age, roomSize);
        }
        return new PersonCalculationAge(age, roomSize);
    }
}
