package org.ratelimit.biz.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
public class BucketDetails extends RequestDetails implements Runnable {

    private int counter;
    private static final int DEFAULT_UPPER_LIMIT_MINUTE = 20;
    private static final int DEFAULT_THRESHOLD_BUCKET_SIZE = 4;
    private static final int DEFAULT_TTL_MILLISEC = 5 * 60 * 1000;


    public BucketDetails(RequestDetails requestDetails) {
        super(requestDetails.requestId, requestDetails.service, requestDetails.ipAddress, requestDetails.userId);
        this.counter = DEFAULT_UPPER_LIMIT_MINUTE;
    }

    public boolean decrementCounter() {
        synchronized (this) {
            if (this.counter == 0) {
                return false;
            }
            this.setTs(Instant.now().toEpochMilli());
            this.counter--;
            return true;
        }
    }

    /**
     * Refilled every minute
     */
    public void refillCounter() {
        if (this.counter > DEFAULT_THRESHOLD_BUCKET_SIZE) {
            return;
        }
        synchronized (this) {
            if (this.counter <= DEFAULT_THRESHOLD_BUCKET_SIZE) {
                this.counter = DEFAULT_UPPER_LIMIT_MINUTE;
            }
        }
    }

    public synchronized boolean closeIfExpired() {
        if((Instant.now().toEpochMilli() - this.getTs()) > DEFAULT_TTL_MILLISEC){
            Thread.currentThread().interrupt();
            return true;
        }
        return false;
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                Thread.sleep(200);
                refillCounter();
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
