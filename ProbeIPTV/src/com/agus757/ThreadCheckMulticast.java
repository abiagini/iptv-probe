package com.agus757;

import java.text.DecimalFormat;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ThreadCheckMulticast extends Thread{
	
	private final static Logger logger = Logger.getLogger("com.agus757.ThreadCheckMulticast");
	private static DecimalFormat df3 = new DecimalFormat("#.##");
	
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
				Thread.sleep(10000);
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
			this.logMissingMulticast(true, delta);			
			multicastMissing = true;			
		} else {							
			multicastMissing = false;
			this.logMissingMulticast(multicastMissing, delta);			
		}		
		return multicastMissing;
	}

	private void logMissingMulticast(boolean missing, long delta) {
		
		
		String eventType = (missing) ? "multicast_missing" : "multicast_recived";
		double lastRecived =(double) delta / 60000;
		
		
		
		logger.log(Level.WARNING,
				Raspberry.id +				
				" " + eventType +
				" " + df3.format(lastRecived) 
		);		
	}

}
