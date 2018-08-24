package com.agus757;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;


public class Main {

    private final static Logger logger = Logger.getLogger("com.agus757");
    
    public static void main(String[] args) {    	
    	
        try {
        	LogManager.getLogManager().readConfiguration(new FileInputStream("logging.properties"));
            Handler consoleHandler = new ConsoleHandler();
            Handler fileHandler = new FileHandler("logger.log", false);
            SimpleFormatter simpleFormatter = new SimpleFormatter();
            //XMLFormatter xmlFormatter = new XMLFormatter();
            fileHandler.setFormatter(simpleFormatter);
            logger.addHandler(fileHandler);
            consoleHandler.setLevel(Level.ALL);
            fileHandler.setLevel(Level.ALL);
            logger.log(Level.INFO, "Programa inicializado");

            Raspberry.id = Integer.parseInt(args[5]);
            
            TransportStreamAnalyzer transportStreamAnalyzer = new TransportStreamAnalyzer();
            transportStreamAnalyzer.analyze(args[1], 56000, args[3]);
            

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
