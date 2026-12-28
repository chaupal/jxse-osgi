package net.jxse.systemtests.colocated;

import net.jxta.impl.pipe.JxtaBiDiPipe;

/**
 * Simple class to store the two ends of an established pipe.
 */
public class PipeEnds {

	public JxtaBiDiPipe acceptedEnd;
	public JxtaBiDiPipe clientEnd;
	
	public PipeEnds(JxtaBiDiPipe acceptedEnd, JxtaBiDiPipe clientEnd) {
		this.acceptedEnd = acceptedEnd;
		this.clientEnd = clientEnd;
	}
	
}
