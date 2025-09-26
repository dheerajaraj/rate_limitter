package org.ratelimit.biz.strategy.TokenBucketRateLimiting;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.ratelimit.biz.entity.BucketDetails;
import org.ratelimit.biz.entity.RequestDetails;
import org.ratelimit.biz.strategy.RateLimitingStrategy;
import org.ratelimit.config.ExecutorServiceConfig;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;

public class TokenBucketRateLimitingStrategyImpl implements RateLimitingStrategy {

    @Getter
    private final HashMap<String, BucketDetails> buckets;
    private static TokenBucketRateLimitingStrategyImpl INSTANCE;
    private final ExecutorService executor;

    private TokenBucketRateLimitingStrategyImpl() {
        this.buckets = new HashMap<>();
        executor = ExecutorServiceConfig.getExecutor();
    }

    @Override
    public boolean allow(RequestDetails request) {
        String key = generateKey(request);
        if (!this.buckets.containsKey(key)) {
            BucketDetails newDetail = new BucketDetails(request);
            this.buckets.put(key, newDetail);
            this.executor.submit(newDetail);
        }
        boolean result = this.buckets.get(key).decrementCounter();
        System.out.println(String.format("Taken a token for key: %s and token count: %d", key, this.buckets.get(key).getCounter()));
        return result;
    }

    @PostConstruct
    public void close() {
        this.executor.shutdownNow();
    }


    private String generateKey(RequestDetails request) {
        return request.getService() + ":" + request.getIpAddress();
    }

    public static TokenBucketRateLimitingStrategyImpl getInstance() {
        if (INSTANCE == null) {
            synchronized (TokenBucketRateLimitingStrategyImpl.class) {
                if (INSTANCE == null) {
                    INSTANCE = new TokenBucketRateLimitingStrategyImpl();
                }
            }
        }
        return INSTANCE;
    }

}
