package com.agus757;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;


public class Main {

    private final static Logger logger = Logger.getLogger("com.agus757");
    private final static String configDir = ""; 
    //private final static String configDir = "/etc/probe-iptv/"; 
    private final static String logDir = "";
    //private final static String logDir = "/var/log/probe-iptv/"; 
    
    private static HashMap<Integer, MulticastConfig> multicastConfigs = new HashMap<>();
    private static TransportStreamAnalyzerThread threads[] = new TransportStreamAnalyzerThread[5];
    
    
    private static String listenInterface;    
    private static String logFile;
    
    
    public static void main(String[] args) {    	
    	
    	Main.readProperties();
    	Main.readLoggingProperties();
    	
        //TransportStreamAnalyzer transportStreamAnalyzer = new TransportStreamAnalyzer();
        //transportStreamAnalyzer.analyze(Main.multicastGroup, Main.multicastPort, Main.listenInterface);
            
        Iterator<Entry<Integer, MulticastConfig>> multicastConfigIterator = multicastConfigs.entrySet().iterator();
        while (multicastConfigIterator.hasNext()) {
        	Map.Entry<Integer, MulticastConfig> entry = multicastConfigIterator.next();
        	
        	Main.threads[entry.getKey()] = new TransportStreamAnalyzerThread();
        	Main.threads[entry.getKey()].setMulticastConfig(entry.getValue());
        	Main.threads[entry.getKey()].setListenInterface(Main.listenInterface);
        	Main.threads[entry.getKey()].start();       	
        	
        }
        
        
    }
    
    
    public static void readProperties() {    	
    	String filePath = Main.configDir + "config.properties";
    	Properties properties = new Properties();
    	
    	try(InputStream inputStream = new FileInputStream(filePath)) {
    		
    		properties.load(inputStream);
    		
    		int i = 1;
    		
    		while (i <= 2) {
    			if (properties.containsKey("network.multicast.group." + i)) {
    				Main.multicastConfigs.put(i, new MulticastConfig(
    					properties.getProperty("network.multicast.name."+i),
    					properties.getProperty("network.multicast.group."+i),
    					Integer.parseInt(properties.getProperty("network.multicast.port."+i))
    				));
    			}
    			i++;
    		}
    				
    		
    		Main.listenInterface = properties.getProperty("network.interface.listen");
    		Main.logFile = properties.getProperty("log.file");
    		Raspberry.id = Integer.parseInt(properties.getProperty("raspberry.id"));
    		
    	} catch (IOException e) {
    		e.printStackTrace();
    	}
    	    	
    }
    
    public static void readLoggingProperties() {
    	

      	try {
      		LogManager.getLogManager().readConfiguration(new FileInputStream(Main.configDir + "logging.properties"));
	        Handler consoleHandler = new ConsoleHandler();
	        Handler fileHandler = new FileHandler(Main.logDir + Main.logFile, false);
	        SimpleFormatter simpleFormatter = new SimpleFormatter();
	        fileHandler.setFormatter(simpleFormatter);
	        logger.addHandler(fileHandler);
	        consoleHandler.setLevel(Level.ALL);
	        fileHandler.setLevel(Level.ALL);
	        logger.log(Level.INFO, "Programa inicializado");
      	
      	} catch (IOException e) {
      		e.printStackTrace();
      	}
	    	
    	
    }
    
}
