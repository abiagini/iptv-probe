package com.agus757;

public class ElementaryStream {

	protected int pid;
	protected int streamType;
	
	
	public ElementaryStream(int pid, int streamType) {
		this.pid = pid;
		this.streamType = streamType;
	}
	
	
	public int getPid() {
		return pid;
	}
	public void setPid(int pid) {
		this.pid = pid;
	}
	public int getStreamType() {
		return streamType;
	}
	public void setStreamType(int streamType) {
		this.streamType = streamType;
	}
	
	
	
}
