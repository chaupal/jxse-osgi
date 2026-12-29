/*
 *  Copyright 1999-2004 The Apache Software Foundation
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package net.jxta.impl.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * This class implements a Generic LRU Cache.
 *
 * @author Ignacio J. Ortega
 * @author Mohamed Abdelaziz
 */

public class LRUCache<K, V> {

    private final Map<K, V> entries;

    /** A zero capacity cache accepts writes but retains no entries. */
    public LRUCache(int capacity) {
        entries = new LinkedHashMap<K, V>(capacity, 0.75f, true) {
            private static final long serialVersionUID = 1L;

            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }

    public synchronized void clear() {
        entries.clear();
    }

    public synchronized int size() {
        return entries.size();
    }

    /** A successful lookup moves the entry to the most recently used end. */
    public synchronized V get(K key) {
        return entries.get(key);
    }

    /** Check membership without changing eviction order. */
    public synchronized boolean contains(K key) {
        return entries.containsKey(key);
    }

    public synchronized void put(K key, V value) {
        entries.put(key, value);
    }

    public synchronized V remove(K key) {
        return entries.remove(key);
    }
}
