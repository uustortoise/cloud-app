package com.hotel.common;

import lombok.Getter;

import java.util.*;

public class TopNQueueWithMaxMin<T extends Comparable<? super T>> {

    private final Queue<T> queue;
    private final PriorityQueue<T> maxHeap;
    private final PriorityQueue<T> minHeap;
    @Getter
    private final int maxSize;

    public TopNQueueWithMaxMin(int maxSize) {
        this.maxSize = maxSize;
        this.queue = new LinkedList<>();
        this.maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        this.minHeap = new PriorityQueue<>();
    }

    public void add(T element) {
        if (queue.size() >= maxSize) {
            T removed = queue.poll();
            maxHeap.remove(removed);
            minHeap.remove(removed);
        }
        queue.offer(element);
        maxHeap.offer(element);
        minHeap.offer(element);
    }

    public T getMax() {
        return maxHeap.peek();
    }

    public T getMin() {
        return minHeap.peek();
    }

    public T getMaxNeedMaxSize() {
        if (queue.size() < maxSize) {
            return null;
        }
        return maxHeap.peek();
    }

    public T getMinNeedMaxSize() {
        if (queue.size() < maxSize) {
            return null;
        }
        return minHeap.peek();
    }

    public int size() {
        return queue.size();
    }

    public void clear() {
        this.queue.clear();
        this.maxHeap.clear();
        this.minHeap.clear();
    }

}
