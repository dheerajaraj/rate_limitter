package org.ratelimit.biz.strategy.TokenBucketRateLimiting;

import org.ratelimit.biz.entity.BucketDetails;

import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class BucketCleanUpJob implements Runnable {

    private final Map<String, BucketDetails> buckets;

    BucketCleanUpJob(Map<String, BucketDetails> buckets) {
        this.buckets = buckets;
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                Thread.sleep(1000);
                for (Map.Entry<String, BucketDetails> entry : buckets.entrySet()) {
                    if (!entry.getValue().closeIfExpired()) {
                        break;
                    }
                    this.buckets.remove(entry.getKey());
                }
            } catch (InterruptedException e) {
                this.buckets.clear();
                return;
            }
        }
    }
}
