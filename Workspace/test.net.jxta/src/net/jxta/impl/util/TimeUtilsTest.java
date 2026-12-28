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

import org.junit.jupiter.api.*;

import net.jxta.core.service.util.TimeUtils;

import static org.junit.jupiter.api.Assertions.*;


/**
 *
 * @author mike
 */
public class TimeUtilsTest {

    

    

    

    @Test
    public void testConstants() {
        assertTrue(TimeUtils.ZEROMILLISECONDS < TimeUtils.AMILLISECOND, "zero milliseconds not less than a millisecond");
        assertTrue(TimeUtils.AMILLISECOND < TimeUtils.ASECOND, "millisecond not less than a second");
        assertTrue(TimeUtils.ASECOND < TimeUtils.AMINUTE, "second not less than a minute");
        assertTrue(TimeUtils.AMINUTE < TimeUtils.ANHOUR, "minute not less than an hour");
        assertTrue(TimeUtils.ANHOUR < TimeUtils.ADAY, "hour not less than a day");
        assertTrue(TimeUtils.ADAY < TimeUtils.AWEEK, "day not less than a week");
        assertTrue(TimeUtils.AWEEK < TimeUtils.AFORTNIGHT, "week not less than a fornight");
        assertTrue(TimeUtils.AFORTNIGHT < TimeUtils.AYEAR, "fornight not less than a year");
        assertTrue(TimeUtils.AYEAR < TimeUtils.ALEAPYEAR, "year not less than a leap year");
    }

    @Test
    public void testTimeNow() {
        long firstNow = TimeUtils.timeNow();

        try {
            Thread.sleep(100);
        } catch (InterruptedException woken) {
            Thread.interrupted();
        }

        long secondNow = TimeUtils.timeNow();

        assertTrue(secondNow > firstNow, "Time is not working");
    }

    @Test
    public void testToAbsoluteTimeMillis1() {
        long relativeNow = TimeUtils.toAbsoluteTimeMillis(0);

        long now = TimeUtils.timeNow();

        assertTrue(now >= relativeNow, "relative now is later than now");

        try {
            Thread.sleep(100);
        } catch (InterruptedException woken) {
            Thread.interrupted();
        }

        long aboutepoch = TimeUtils.toAbsoluteTimeMillis(-now);

        assertTrue(aboutepoch >= 0, "epoch is not before now");

        long inTheFuture = TimeUtils.toAbsoluteTimeMillis(10000);

        assertTrue(inTheFuture >= now, "Time is running backwards");

        long forever = TimeUtils.toAbsoluteTimeMillis(Long.MAX_VALUE);

        assertTrue(forever == Long.MAX_VALUE, "forever is not the end of time");

        long almostForever = TimeUtils.toAbsoluteTimeMillis(Long.MAX_VALUE - 1);

        assertTrue(almostForever == Long.MAX_VALUE, "Almost forever was not enough");

        long bigbang = TimeUtils.toAbsoluteTimeMillis(Long.MIN_VALUE);

        assertTrue(bigbang == Long.MIN_VALUE, "all time is is not the start of time.");

        long longlongago = TimeUtils.toAbsoluteTimeMillis(Long.MIN_VALUE + 1);

        assertTrue(longlongago < now, "long long ago is not when it should be");

        long rightaway = TimeUtils.toAbsoluteTimeMillis(0);

        assertTrue(rightaway >= now, "right away should not be less than now.");

    }

    @Test
    public void testToRelativeTime() {
        long justpast = TimeUtils.toRelativeTimeMillis(-1);

        assertTrue((justpast > Long.MIN_VALUE) && (justpast < Long.MAX_VALUE), "-1 is not a mapped value");

        long now = TimeUtils.toRelativeTimeMillis(0);

        assertTrue((now > Long.MIN_VALUE) && (now < Long.MAX_VALUE), "0 is not a mapped value");

        long beginingoftime = TimeUtils.toRelativeTimeMillis(Long.MIN_VALUE);

        assertTrue(beginingoftime == Long.MIN_VALUE, "beginging of time not beginging of time");

        long endoftime = TimeUtils.toRelativeTimeMillis(Long.MAX_VALUE);

        assertTrue(endoftime == Long.MAX_VALUE, "end of time not end of time");
    }

    /*public void testTimeWarp() {

        assertTrue("Warper active", TimeUtils.WARPBEGAN == 0L); // private API

        TimeUtils.TIMEWARP = 0; // private API

        long now = TimeUtils.timeNow();

        TimeUtils.timeWarp(10000000);

        long later = TimeUtils.timeNow();

        assertTrue("later wasn't after now", later > now);
    }*/

    @Test
    public void testAutoWarper() {

        assertTrue(TimeUtils.WARPFACTOR == 1.0, "Warper already active"); // private API

        TimeUtils.TIMEWARP = 0; // private API

        long start = TimeUtils.timeNow();

        TimeUtils.autoWarp(TimeUtils.AWEEK / TimeUtils.ASECOND);

        try {
            Thread.sleep(3 * TimeUtils.ASECOND);
        } catch (InterruptedException woken) {
            Thread.interrupted();
        }

        long muchLater = TimeUtils.timeNow();

        assertTrue(TimeUtils.toRelativeTimeMillis(muchLater, start) >= (3 * TimeUtils.AWEEK), "much later wasn't in the future.");
    }
}
