package com.agus757;

public class TransportStreamAnalyzerThread extends Thread{

	protected String listenInterface;
	protected MulticastConfig multicastConfig;
	protected TransportStreamAnalyzer transportStreamAnalyzer = new TransportStreamAnalyzer();
	
	public void run() {	
		
		this.transportStreamAnalyzer.analyze(multicastConfig.getName(),multicastConfig.getGroup(), multicastConfig.getPort(), this.listenInterface);
		
		
	}
	
	public void setMulticastConfig (MulticastConfig multicastConfig) {
		this.multicastConfig = multicastConfig;
	}
	
	public void setListenInterface(String listenInterface) {
		this.listenInterface = listenInterface;
	}
	
}
