package com.example.deeperjavatask.tracking;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RequestCounterService {

    private final AtomicInteger activeRequests = new AtomicInteger(0);

    public void increment() {
        activeRequests.incrementAndGet();
    }

    public void decrement() {
        activeRequests.decrementAndGet();
    }

    public int getCurrentActiveRequests() {
        return activeRequests.get();
    }
}

