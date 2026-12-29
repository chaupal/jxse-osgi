/*
 * Copyright (c) 2002-2007 Sun Microsystems, Inc.  All rights reserved.
 *
 *  The Sun Project JXTA(TM) Software License
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice,
 *     this list of conditions and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice,
 *     this list of conditions and the following disclaimer in the documentation
 *     and/or other materials provided with the distribution.
 *
 *  3. The end-user documentation included with the redistribution, if any, must
 *     include the following acknowledgment: "This product includes software
 *     developed by Sun Microsystems, Inc. for JXTA(TM) technology."
 *     Alternately, this acknowledgment may appear in the software itself, if
 *     and wherever such third-party acknowledgments normally appear.
 *
 *  4. The names "Sun", "Sun Microsystems, Inc.", "JXTA" and "Project JXTA" must
 *     not be used to endorse or promote products derived from this software
 *     without prior written permission. For written permission, please contact
 *     Project JXTA at http://www.jxta.org.
 *
 *  5. Products derived from this software may not be called "JXTA", nor may
 *     "JXTA" appear in their name, without prior written permission of Sun.
 *
 *  THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED WARRANTIES,
 *  INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND
 *  FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL SUN
 *  MICROSYSTEMS OR ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT,
 *  INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 *  LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA,
 *  OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 *  LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 *  NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE,
 *  EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 *  JXTA is a registered trademark of Sun Microsystems, Inc. in the United
 *  States and other countries.
 *
 *  Please see the license information page at :
 *  <http://www.jxta.org/project/www/license.html> for instructions on use of
 *  the license in source files.
 *
 *  ====================================================================
 *
 *  This software consists of voluntary contributions made by many individuals
 *  on behalf of Project JXTA. For more information on Project JXTA, please see
 *  http://www.jxta.org.
 *
 *  This license is based on the BSD license adopted by the Apache Foundation.
 */
package net.jxta.impl.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


/**
 *
 * @author hamada
 */
public class LRUCacheTest {
    int iterations = Integer.getInteger("jxse.lru.iterations", 100_000);
    LRUCache<Integer, Integer> cache = new LRUCache<Integer, Integer>(50);
    

    

    

    @Test
    public void testLoad() {
        for (int i=0; i < iterations; i++) {
            cache.put(i, i);
        }
        assertEquals(Math.min(50, iterations), cache.size());
        assertEquals(Integer.valueOf(iterations - 1), cache.get(iterations - 1));
        assertFalse(cache.contains(iterations - 51));
    }

    @Test
    public void readingAnEntryProtectsItFromEviction() {
        for (int i = 0; i < 50; i++) cache.put(i, i);
        assertEquals(Integer.valueOf(0), cache.get(0));
        cache.put(50, 50);
        assertTrue(cache.contains(0));
        assertFalse(cache.contains(1));
    }

    @Test
    public void removalReleasesCapacityAndAllowsReinsertion() {
        LRUCache<String, Integer> entries = new LRUCache<>(2);
        entries.put("a", 1);
        entries.put("b", 2);
        assertEquals(1, entries.remove("a").intValue());
        assertNull(entries.remove("a"));
        assertFalse(entries.contains("a"));
        assertNull(entries.get("a"));
        assertEquals(1, entries.size());
        entries.put("a", 3);
        assertEquals(2, entries.size());
        assertEquals(2, entries.get("b").intValue());
        entries.clear();
        assertEquals(0, entries.size());
        assertNull(entries.get("a"));
    }

    @Test
    public void replacementRefreshesOrderButContainsDoesNot() {
        LRUCache<String, Integer> entries = new LRUCache<>(2);
        entries.put("a", 1);
        entries.put("b", 2);
        entries.put("a", 3);
        assertTrue(entries.contains("b"));
        entries.put("c", 4);
        assertNull(entries.get("b"));
        assertEquals(3, entries.get("a").intValue());
    }

    @Test
    public void capacityBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<>(-1));
        LRUCache<Integer, Integer> empty = new LRUCache<>(0);
        empty.put(1, 1);
        assertEquals(0, empty.size());
        assertFalse(empty.contains(1));
        LRUCache<Integer, Integer> one = new LRUCache<>(1);
        one.put(1, 1);
        one.put(2, 2);
        assertFalse(one.contains(1));
        assertEquals(1, one.size());
    }
}
