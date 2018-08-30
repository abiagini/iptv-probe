package com.agus757;

import java.net.DatagramPacket;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;


public class TransportStreamAnalyzer {

    private final static Logger logger = Logger.getLogger("com.agus757.TransportStreamAnalyzer");

    protected Multicast multicast;
    protected HashMap<Integer, Integer> continuityCounter = new HashMap<>();
    protected HashMap<Integer, Integer> lastContinuityCounter = new HashMap<>();
    protected HashMap<Integer, Boolean> continuityCounterRepeated = new HashMap<>();
    protected long unixTime = 0;

    public void testingLog()
    {
        logger.log(Level.WARNING, "Holis desde TransportStreamAnalyzer");
    }

    public void analyze(String group, int port, String listenInterface){
        DatagramPacket datagramPacket;
        TransportStreamHeader transportStreamHeader;
        this.multicast = new Multicast(port, group, listenInterface, 1316);
        multicast.createSocket();

        while (true){
            datagramPacket = multicast.receive();
            byte buffer[] = datagramPacket.getData();
            byte packet[] = new byte[188];

            for(int i = 0; i<=(datagramPacket.getLength()-188);i = i + 188) {
                System.arraycopy(buffer, i, packet, 0, 188);
                transportStreamHeader = this.parseTransportStreamHeader(packet);

                processContinuityCounter(transportStreamHeader);

            }    

        }


    }

    private void processContinuityCounter(TransportStreamHeader transportStreamHeader) {
        if (!this.continuityCounter.containsKey(transportStreamHeader.getPid())) {
            this.continuityCounter.put(transportStreamHeader.getPid(), 0);
            this.lastContinuityCounter.put(transportStreamHeader.getPid(), transportStreamHeader.getContinuityCount());
            this.continuityCounterRepeated.put(transportStreamHeader.getPid(), false);
        } else {
            this.checkContinuityCounter(transportStreamHeader.getPid(), transportStreamHeader.getContinuityCount());
        }
    }

    public TransportStreamHeader parseTransportStreamHeader(byte buffer[])
    {
        TransportStreamHeader transportStreamHeader = new TransportStreamHeader();

        transportStreamHeader.setSyncByte(buffer[0] & 0xff);
        transportStreamHeader.setTransportErrorIndicator((buffer[1] &  0xff) >> 7 );
        transportStreamHeader.setPayloadUnitStartIndicator((buffer[1] & 0x01) >> 6);
        transportStreamHeader.setTransportPriority((buffer[1] & 0x01) >> 5);
        transportStreamHeader.setPid( ((buffer[1] & 0x1f) << 8) + (buffer[2] & 0xff));
        transportStreamHeader.setTransportScramblingControl( (buffer[3] & 0x03) >> 6 );
        transportStreamHeader.setAcaptationField( (buffer[3] & 0x03) >> 4);
        transportStreamHeader.setContinuityCount( buffer[3] & 0x0f );

        return transportStreamHeader;
    }

    public void checkContinuityCounter(int pid, int continuityCounter) {

        int lastContinuityCounterValue = this.lastContinuityCounter.get(pid);
        this.lastContinuityCounter.put(pid, continuityCounter);
        int delta = continuityCounter - lastContinuityCounterValue;

        try {
            if (delta == 0 && this.continuityCounterRepeated.get(pid)) {
                this.continuityCounter.put(pid, this.continuityCounter.get(pid) + 1);                
                this.logContinuityError();
            } else if (delta == 0 && !this.continuityCounterRepeated.get(pid)) {
                this.continuityCounterRepeated.put(pid, true);
            }

            if (delta != 1 && delta != -15 && delta != 0) {
                this.continuityCounter.put(pid, this.continuityCounter.get(pid) + 1);
                this.continuityCounterRepeated.put(pid, false);                
                this.logContinuityError();
            } else {
                this.continuityCounterRepeated.put(pid, false);
            }
        } catch (Exception e){
            e.printStackTrace();
        }

    }

    protected void logContinuityError()
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	
    	logger.log(Level.WARNING, 
    			Raspberry.id + 
    			" " + this.unixTime + 
    			" " + ThreadLocalRandom.current().nextInt(0,999999) + 
    			" continuity_error"    			
    	);
    }
    
    public void printInfo()
    {
        Iterator iterator = this.continuityCounter.entrySet().iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }


}
