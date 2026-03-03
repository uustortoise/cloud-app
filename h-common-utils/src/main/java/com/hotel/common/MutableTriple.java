package com.hotel.common;

public class MutableTriple<T, U, V> {

    public T first;
    public U second;
    public V third;

    public MutableTriple(T first, U second, V third) {
        this.first = first;
        this.second = second;
        this.third = third;
    }

    @Override
    public String toString() {
        return "MutableTriple{" +
                "first=" + first +
                ", second=" + second +
                ", third=" + third +
                '}';
    }
}