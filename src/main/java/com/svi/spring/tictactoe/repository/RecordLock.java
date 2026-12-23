package com.svi.spring.tictactoe.repository;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * One lock per record file. A lock exists only while a thread holds it or waits for it, so the
 * map never keeps a lock for a file that nobody is using.
 */
@Component
public class RecordLock {
    private final ConcurrentMap<String, CountedLock> locks = new ConcurrentHashMap<>();

    /**
     * Takes the locks of all keys, always in the same (sorted) order so that two requests that
     * need the same files can never wait for each other forever.
     */
    public <T> T withLocks(Collection<String> keys, Supplier<T> action) {
        List<String> held = new ArrayList<>();
        try {
            for (String key : new TreeSet<>(keys)) {
                acquire(key);
                held.add(key);
            }
            return action.get();
        } finally {
            held.reversed().forEach(this::release);
        }
    }

    public void runWithLocks(Collection<String> keys, Runnable action) {
        withLocks(keys, () -> {
            action.run();
            return null;
        });
    }

    private void acquire(String key) {
        CountedLock counted = locks.compute(key, (name, existing) -> {
            CountedLock lock = existing == null ? new CountedLock() : existing;
            lock.users++;
            return lock;
        });
        counted.lock.lock();
    }

    private void release(String key) {
        locks.get(key).lock.unlock();
        locks.computeIfPresent(key, (name, existing) -> --existing.users == 0 ? null : existing);
    }

    private static final class CountedLock {
        private final ReentrantLock lock = new ReentrantLock();
        private int users;
    }
}
