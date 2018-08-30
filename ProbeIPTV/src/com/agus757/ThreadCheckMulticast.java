package com.agus757;

import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ThreadCheckMulticast extends Thread{
	
	private final static Logger logger = Logger.getLogger("com.agus757.ThreadCheckMulticast");
	
	public void run() {
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}		
		boolean multicastMissing = false;
		while (true) {
			multicastMissing = checkMukticastMissing(multicastMissing);		
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	private boolean checkMukticastMissing(boolean multicastMissing) {
		long delta;
		delta = System.currentTimeMillis() - Multicast.lastPacketInMillis ;
		if (delta >= 1000) {							
			this.logMissingMulticast(true);			
			multicastMissing = true;			
		} else {
			if (multicastMissing) {					
				multicastMissing = false;
				this.logMissingMulticast(multicastMissing);
			}
		}		
		return multicastMissing;
	}

	private void logMissingMulticast(boolean missing) {
		
		long unixTime = System.currentTimeMillis() / 1000L;
		String eventType = (missing) ? "multicast_missing" : "multicast_restored";
		
		logger.log(Level.WARNING,
				Raspberry.id + 
				" " + unixTime +
				" " + ThreadLocalRandom.current().nextInt(0,999999) +
				" " + eventType 
		);		
	}

}
