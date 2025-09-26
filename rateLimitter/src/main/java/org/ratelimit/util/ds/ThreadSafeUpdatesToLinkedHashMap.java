package org.ratelimit.util.ds;

import org.ratelimit.biz.entity.BucketDetails;

import java.util.HashSet;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Implementation of head-tail locking for LinkedHashMap:
 * Locks only the head and tail of the linkedList when removing and adding
 * Buckets (used when updating existing buckets timestamps).
 */
public class ThreadSafeUpdatesToLinkedHashMap<K, V> {
    private final ReentrantLock headTailLock;
    private final HashSet<BucketDetails> bucketSet;
    private BucketDetails head;
    private BucketDetails tail;

    public ThreadSafeUpdatesToLinkedHashMap(K key, V value) {
        this.headTailLock = new  ReentrantLock();
        this.bucketSet = new  HashSet<>();
    }
}
