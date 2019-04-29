package com.agus757;

import java.net.DatagramPacket;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;


public class TransportStreamAnalyzer {

    private final static Logger logger = Logger.getLogger("com.agus757.TransportStreamAnalyzer");

    
    
    
    protected int packetsReceived = 0;
    protected long initial = 0;    
    protected long timeInSeconds = 0;
    protected long bytes = 18800000;
    protected long bytesForSecond = 0;
    protected double megabitsForSecond = 0;
    
    protected String name;
    protected ProgramAssociationTable programAssociationTable = new ProgramAssociationTable();
    protected Multicast multicast;
    protected HashMap<Integer, Integer> continuityCounter = new HashMap<>();
    protected HashMap<Integer, Integer> lastContinuityCounter = new HashMap<>();
    protected HashMap<Integer, Boolean> continuityCounterRepeated = new HashMap<>();
    protected HashMap<Integer, String> pidType = new HashMap<>();
    protected HashMap<Integer, Boolean> pidAppearances = new HashMap<>();
    protected long unixTime = 0;
    protected boolean packetHasPayload; 
    protected int payloadBegin;
    protected boolean patDecoded = false;
    protected boolean pmtDecoded = false;
    protected int tsSyncLoss = 0;
    protected long lastPat = 0;
    protected long lastPmt = 0;
    protected long lastPacket = 0;
    protected long actualPacket = 0;
    
    public void testingLog()
    {
        logger.log(Level.WARNING, "Holis desde TransportStreamAnalyzer");
    }

    public void analyze(String name, String group, int port, String listenInterface){
    	this.name = name;
        DatagramPacket datagramPacket;
        TransportStreamHeader transportStreamHeader;
        AdaptationField  adaptationField;
        this.multicast = new Multicast(this.name, port, group, listenInterface, 1316);
        multicast.createSocket();
        
        initial = System.currentTimeMillis();
        while (true){
            datagramPacket = multicast.receive();
            byte buffer[] = datagramPacket.getData();
            byte packet[] = new byte[188];
            
            
            this.actualPacket = System.currentTimeMillis(); 

            for(int i = 0; i<=(datagramPacket.getLength()-188);i = i + 188) {            	
                System.arraycopy(buffer, i, packet, 0, 188);               
                
                transportStreamHeader = this.parseTransportStreamHeader(packet);
                
                if (transportStreamHeader.getSyncByte() == 0x47) {
                	
                	this.tsSyncLoss = 0;
                
	                adaptationField = this.parseAdaptationField(transportStreamHeader, packet);
	
	                processContinuityCounter(transportStreamHeader);
	                proccessAppearances(transportStreamHeader);
	                
	                if (transportStreamHeader.getPid() == 0) {
	                	this.proccessProgramAssociationTable(transportStreamHeader, packet);
	                } else if (transportStreamHeader.getPid() == 1) {
	                	this.pidType.put(1, "CAT");
	                	// Aca debería procesar la CAT
	                } else if (transportStreamHeader.getPid() == 2) {
	                	this.pidType.put(2, "TSDT");
	                	// Aca debería procesar la TSDT
	                } else if (transportStreamHeader.getPid() == 8191) {
	                	// NULL PACKET
	                	this.pidType.put(8191, "null");
	                }
	                
	                if (this.packetHasPayload) {
	                	
	                	if (this.programAssociationTable.programExists(transportStreamHeader.getPid()) && patDecoded) {
	                		this.proccessProgramMapTable(transportStreamHeader, packet);
	                	}
	                	                	
	                }
                } else {
                	this.tsSyncLoss++;
                	logSyncByteError();
                	checkTsSyncLoss();
                }

                
                calculateBitRate();
                
                
            }  
            
            this.lastPacket = this.actualPacket;
            

        }


    }

	private void calculateBitRate() {
		packetsReceived++;
		
		if (this.packetsReceived >= 100000) {
			
			timeInSeconds = (System.currentTimeMillis() - initial) / 1000;   	
		
			
			bytesForSecond = bytes / timeInSeconds;
			
			megabitsForSecond = bytesForSecond * 0.000008;     
			
			logBitRate(megabitsForSecond);
			
			this.packetsReceived = 0;
			initial = System.currentTimeMillis();
		}
	}

	private void checkTsSyncLoss() {
		if (this.tsSyncLoss >= 3) {
			this.logTsSyncLoss();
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
    
    private void proccessAppearances(TransportStreamHeader transportStreamHeader) {
    	this.pidAppearances.put(transportStreamHeader.getPid(), true);   	
    }

    public TransportStreamHeader parseTransportStreamHeader(byte buffer[])
    {
        TransportStreamHeader transportStreamHeader = new TransportStreamHeader();

        transportStreamHeader.setSyncByte(buffer[0] & 0xff);
        transportStreamHeader.setTransportErrorIndicator((buffer[1] &  0xff) >> 7 );
        transportStreamHeader.setPayloadUnitStartIndicator((buffer[1] & 0x40) >> 6);
        transportStreamHeader.setTransportPriority((buffer[1] & 0x01) >> 5);
        transportStreamHeader.setPid( ((buffer[1] & 0x1f) << 8) + (buffer[2] & 0xff));
        transportStreamHeader.setTransportScramblingControl( (buffer[3] & 0x03) >> 6 );
        transportStreamHeader.setAcaptationFieldControl( (buffer[3] & 0x30) >> 4);
        transportStreamHeader.setContinuityCount( buffer[3] & 0x0f );

        return transportStreamHeader;
    }

    public AdaptationField parseAdaptationField(TransportStreamHeader transportStreamHeader, byte packet[]) {
    	
    	AdaptationField adaptationField = new AdaptationField();
    	adaptationField.setAdaptationFieldLength(0);
    	this.packetHasPayload = false;    	
    	
    	if (transportStreamHeader.getAcaptationFieldControl() == 2 || transportStreamHeader.getAcaptationFieldControl() == 3) {    	
    		adaptationField.setAdaptationFieldLength(packet[4] & 0xff);    		
    	}
    	
    	if (transportStreamHeader.getAcaptationFieldControl() == 1 || transportStreamHeader.getAcaptationFieldControl() == 3) {
    		this.packetHasPayload = true;
    		
    		if (transportStreamHeader.getPayloadUnitStartIndicator() == 0) {
    			this.payloadBegin = 4 + adaptationField.getAdapationFieldLength();
    		} else {
    			this.payloadBegin = 4 + adaptationField.getAdapationFieldLength() + 1 + (packet[4+adaptationField.getAdapationFieldLength()] & 0xff);    			
    		}    				
    		
    	}    	
    	
    	return adaptationField;
    } 
    
    public void checkContinuityCounter(int pid, int continuityCounter) {

        int lastContinuityCounterValue = this.lastContinuityCounter.get(pid);
        this.lastContinuityCounter.put(pid, continuityCounter);
        int delta = continuityCounter - lastContinuityCounterValue;

        try {
            if (delta == 0 && this.continuityCounterRepeated.get(pid)) {
                this.continuityCounter.put(pid, this.continuityCounter.get(pid) + 1);                
                this.logContinuityError(pid);
            } else if (delta == 0 && !this.continuityCounterRepeated.get(pid)) {
                this.continuityCounterRepeated.put(pid, true);
            }

            if (delta != 1 && delta != -15 && delta != 0) {
                this.continuityCounter.put(pid, this.continuityCounter.get(pid) + 1);
                this.continuityCounterRepeated.put(pid, false);                
                this.logContinuityError(pid);
            } else {
                this.continuityCounterRepeated.put(pid, false);
            }
        } catch (Exception e){
            e.printStackTrace();
        }

    }

    protected void logContinuityError(int pid)
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	
    	logger.log(Level.WARNING, 
    			Raspberry.id +		    			 
    			" continuity_error" +
    			" " + this.name + 
    			" " + pid + 
    			" " + this.pidType.get(pid)
    	);
    }
    
    protected void logTsSyncLoss() 
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	logger.log(Level.WARNING, 
    			Raspberry.id +		    			 
    			" ts_sync_loss" +
    			" " + this.name
    	);
    }
    
    protected void logSyncByteError() 
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	logger.log(Level.WARNING, 
    			Raspberry.id +		    			 
    			" sync_byte_error" +
    			" " + this.name
    	);
    }
    
    protected void logPatRepetitionTime() 
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	logger.log(Level.WARNING, 
    			Raspberry.id +		    			 
    			" pat_error" +
    			" " + this.name + 
    			" repetition_rate"
    	);
    }
    
    protected void logPmtRepetitionTime() 
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	logger.log(Level.WARNING, 
    			Raspberry.id +		    			 
    			" pmt_error" +
    			" " + this.name + 
    			" repetition_rate"
    	);
    }

    protected void logBitRate(double bitRate) 
    {
    	this.unixTime = System.currentTimeMillis() / 1000L;
    	logger.log(Level.INFO, 
    			Raspberry.id +		    			 
    			" bit_rate" +
    			" " + this.name + 
    			" " + bitRate
    	);
    }
    
    private void proccessProgramAssociationTable(TransportStreamHeader transportStreamHeader, byte packet[]) {
    	
    	if (((this.actualPacket - this.lastPat) >= 500) && this.patDecoded) {    		
    		this.logPatRepetitionTime();    		
    	}
    	
    	this.lastPat = this.actualPacket;    	
    	this.patDecoded = true;
    	this.pidType.put(0, "PAT");
    	
    	this.programAssociationTable.setTableId(packet[this.payloadBegin] & 0xff);
    	this.programAssociationTable.setSectionSyntaxIndicator((packet[this.payloadBegin + 1] & 0x80) >> 7);
    	this.programAssociationTable.setSectionLength( ((packet[this.payloadBegin + 1] & 0x0f) << 8) + (packet[this.payloadBegin + 2] &  0xff) );
    	this.programAssociationTable.setTransportStreamId( (packet[this.payloadBegin + 3] & 0xff ) << 8 + (packet[this.payloadBegin + 4] & 0xff) );
    	//this.programAssociationTable.setVersionNumber( (packet[this.payloadBegin + 6] & 0x1e) >> 1);
    	this.programAssociationTable.setCurrentNextIndicatoru((packet[this.payloadBegin + 5] & 0x01));
    	this.programAssociationTable.setSectionNumber((packet[this.payloadBegin + 6] & 0xff) );
    	this.programAssociationTable.setLastSectionNumber(packet[this.payloadBegin + 7] & 0xff);
    	    	
    	for(int i=8;i<=(this.programAssociationTable.getSectionLength()-4); i=i+4) {
    		
    		int programNumber = ((packet[this.payloadBegin + i] & 0xff) << 8 ) + (packet[this.payloadBegin + i + 1] & 0xff);
    		int pid = ((packet[this.payloadBegin + i + 2] & 0x1f) << 8) + (packet[this.payloadBegin + ( i + 3)] & 0xff);
    		
    		if (!this.programAssociationTable.programExists(pid)) {
    			this.programAssociationTable.setProgram(programNumber, pid);
    			
    			if (programNumber == 0) {
    				this.pidType.put(pid, "NIT");    				
    			} else {     			
    				this.pidType.put(pid, "PMT");    				
    			}
    			this.pidAppearances.put(pid, false);
    		}
    	}
    	
    }
    
    private void proccessProgramMapTable(TransportStreamHeader transportStreamHeader, byte packet[]) {
    	
    	
    	if (((this.actualPacket - this.lastPmt) >= 500) && this.pmtDecoded) {    		
    		this.logPmtRepetitionTime();    		
    	}
    	
    	this.lastPmt = this.actualPacket;    	
    	this.pmtDecoded = true;
    	
    	
    	
    	
    	ProgramMapTable programMapTable = this.programAssociationTable.getProgramMapTable(transportStreamHeader.getPid());    	
    	programMapTable.setSectionLength( ((packet[this.payloadBegin + 1]& 0x0f) << 8) + (packet[this.payloadBegin + 2] & 0xff) );    	
    	programMapTable.setProgramInfoLength( ((packet[this.payloadBegin + 10]& 0x0f) << 8) + (packet[this.payloadBegin + 11] & 0xff) );
    
    	
    	int i = this.payloadBegin + 12 + programMapTable.getProgramInfoLength();
    	
    	while (i < programMapTable.getSectionLength()) {
    		
    		int streamType = packet[i] & 0xff;
        	int elementaryStreamPid = ((packet[i+1] & 0x1f) << 8) + (packet[i+2] & 0xff) ;
    		int esInfoLength = ((packet[i+3] & 0x0f) << 8) + (packet[i+4] & 0xff);
    		i = i + 5 + esInfoLength;
    		
    		
    		if (!programMapTable.elementaryStreamExists(elementaryStreamPid)) {
        		programMapTable.addElementaryStream(elementaryStreamPid, streamType);
        		this.pidType.put(elementaryStreamPid, "ES");   
        		this.pidAppearances.put(elementaryStreamPid, false);
        	}
    		
    	}
    	
    	
    	
    }

}
