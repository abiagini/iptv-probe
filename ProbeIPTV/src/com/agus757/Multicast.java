package com.agus757;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

public class Multicast {

	protected String name;
    protected int port;
    protected String group;
    protected String listenInterface;
    protected int packetLength;
    protected MulticastSocket multicastSocket;
    protected byte buffer[];
    public static long lastPacketInMillis;
    protected Thread threadCheckMulticast = new ThreadCheckMulticast();

    public Multicast (String name, int port, String group, String listenInterface, int packetLength)
    {
    	this.name = name;
        this.port =  port;
        this.group  = group;
        this.listenInterface = listenInterface;
        this.packetLength = 2000;
        this.buffer = new byte[this.packetLength];    
        
        
    }

    public void createSocket ()
    {
        try {
            this.multicastSocket = new MulticastSocket(this.port);
            
            this.multicastSocket.setInterface(InetAddress.getByName(this.listenInterface));
            
            this.multicastSocket.joinGroup(InetAddress.getByName(this.group));         
            this.threadCheckMulticast.setName(name);            
            
            this.threadCheckMulticast.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        
    }

    public DatagramPacket receive ()
    {
        DatagramPacket datagramPacket = new DatagramPacket(this.buffer, this.buffer.length);

        try {
            this.multicastSocket.receive(datagramPacket);
            Multicast.lastPacketInMillis = System.currentTimeMillis();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return datagramPacket;
    }

    public void close()
    {
        //this.multicastSocket.leaveGroup(InetAddress.getByName(this.group));
        this.multicastSocket.close();
    }



}
