package com.agus757;

public class MulticastConfig {
	
	protected String name;
	protected String group;
	protected int port;
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getGroup() {
		return group;
	}
	public void setGroup(String group) {
		this.group = group;
	}
	public int getPort() {
		return port;
	}
	public void setPort(int port) {
		this.port = port;
	}
	
	public MulticastConfig (String name, String group, int port) {
		this.name = name;
		this.group = group;
		this.port = port;
	}

}
