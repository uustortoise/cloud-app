package com.hotel.common;

public class MutablePair<T, U> {

    public MutablePair(T first, U second) {
        this.second = second;
        this.first = first;
    }

    public T first;
    public U second;

    @Override
    public String toString() {
        return "MutablePair{" +
                "first=" + first +
                ", second=" + second +
                '}';
    }
}
