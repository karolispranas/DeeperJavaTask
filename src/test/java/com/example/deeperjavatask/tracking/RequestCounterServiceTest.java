package com.example.deeperjavatask.tracking;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class RequestCounterServiceTest {

    @Test
    void shouldReflectExactConcurrentCount_underParallelLoad() throws InterruptedException {
        RequestCounterService counterService = new RequestCounterService();

        int threadCount = 50;
        AtomicInteger observedMax = new AtomicInteger(0);
        CountDownLatch allStarted = new CountDownLatch(threadCount);
        CountDownLatch releaseAll = new CountDownLatch(1);
        CountDownLatch allFinished = new CountDownLatch(threadCount);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                counterService.increment();
                allStarted.countDown();
                try {
                    releaseAll.await(5, TimeUnit.SECONDS);
                    observedMax.updateAndGet(current -> Math.max(current, counterService.getCurrentActiveRequests()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    counterService.decrement();
                    allFinished.countDown();
                }
            });
        }

        assertThat(allStarted.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(counterService.getCurrentActiveRequests()).isEqualTo(threadCount);

        releaseAll.countDown();
        assertThat(allFinished.await(5, TimeUnit.SECONDS)).isTrue();
        pool.shutdown();

        assertThat(observedMax.get()).isEqualTo(threadCount);
        assertThat(counterService.getCurrentActiveRequests()).isEqualTo(0);
    }

}
