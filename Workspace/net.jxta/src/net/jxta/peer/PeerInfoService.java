/*
 * Copyright (c) 2001-2007 Sun Microsystems, Inc.  All rights reserved.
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

package net.jxta.peer;

import net.jxta.peergroup.core.ModuleClassID;
import net.jxta.service.Service;

/** Peer information and monitoring capabilities advertised by a peer. */
public interface PeerInfoService extends Service {

    /**
     * See if Local Monitoring is available on this Peer
     * Local monitoring is only available if you are using a version of
     * of jxta.jar that was build with metering activated.  <p>
     * <p/>
     * See the document:
     * <UL>
     * <LI> <I> Building and Configuring JXTA with Monitoring Capabilities </I> </LI>
     * </UL>
     *
     * @return true if local monitoring is available
     */
    public boolean isLocalMonitoringAvailable();

    /**
     * See if Local monitoring is available from a specific ServiceMonitor.
     * Local monitoring is only available if you are using a version of
     * of jxta.jar that was build with metering activated.  <p>
     * <p/>
     * See the document:
     * <UL>
     * <LI> <I> Building and Configuring JXTA with Monitoring Capabilities </I> </LI>
     * </UL>
     *
     * @param moduleClassID The Module classID of the ServiceMonitor.  Note that the ServiceMonitor
     *                      moduleClassID is not the same as moduleClassID of the Service
     *                      being monitored.
     * @return true if local monitoring is available for a specific module
     */
    public boolean isLocalMonitoringAvailable(ModuleClassID moduleClassID);

    /**
     * Asynchronous reporting of Monitored data may be obtained only at rates supported by
     * the MonitorManager on the peer.  This method returns the locally supported rates (in milliseconds)
     * @return all supported rates
     */
    public long[] getSupportedReportRates();

    /**
     * Asynchronous reporting of Monitored data may be obtained only at rates supported by
     * the MonitorManager on the peer.  This method validates whether a specific
     * rate (in milliseconds) is locally supported.
     * @param reportRate the report rate to check
     * @return true if a report rate is supported
     */
    public boolean isSupportedReportRate(long reportRate);

    /**
     * Asynchronous reporting of Monitored data may be obtained only at rates supported by
     * the MonitorManager on the peer.  This method supplies the closest (rounded up)
     * rate (in milliseconds) to the specified rate that is locally supported.
     * @param desiredReportRate the desired rate
     * @return the desired rate
     */
    public long getBestReportRate(long desiredReportRate);
}
