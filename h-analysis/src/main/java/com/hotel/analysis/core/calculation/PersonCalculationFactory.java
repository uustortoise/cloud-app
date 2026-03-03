package com.hotel.analysis.core.calculation;

public interface PersonCalculationFactory {
    BasePersonCalculation buildCalculation(int age, float roomSize);
}
