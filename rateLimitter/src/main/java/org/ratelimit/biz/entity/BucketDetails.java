package org.ratelimit.biz.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
public class BucketDetails extends RequestDetails implements Runnable {

    private int counter;
    private final Object counterLock;
    private static final int DEFAULT_UPPER_LIMIT_MINUTE = 20;
    private static final int DEFAULT_TTL_MILLISEC = 5 * 60 * 1000;
    private static final int DEFAULT_REFILL_TIME_MILLISEC = 200;


    public BucketDetails(RequestDetails requestDetails) {
        super(requestDetails.requestId, requestDetails.service, requestDetails.ipAddress, requestDetails.userId);
        this.counter = DEFAULT_UPPER_LIMIT_MINUTE;
        counterLock = new Object();
    }

    public boolean decrementCounter() {
        synchronized (this.counterLock) {
            if (this.counter == 0) {
                return false;
            }
            this.setTs(Instant.now().toEpochMilli());
            this.counter--;
            return true;
        }
    }

    /**
     * Refill bucket
     */
    public void refillCounter() {
        synchronized (this.counterLock) {
            this.counter++;
        }
    }

    public synchronized boolean closeIfExpired() {
        if ((Instant.now().toEpochMilli() - this.getTs()) > DEFAULT_TTL_MILLISEC) {
            Thread.currentThread().interrupt();
            return true;
        }
        return false;
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                Thread.sleep(DEFAULT_REFILL_TIME_MILLISEC);
                refillCounter();
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
