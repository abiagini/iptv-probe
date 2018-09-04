package com.agus757;

import java.util.HashMap;

public class ProgramMapTable {

	protected int pid;
	protected int tableId;
	protected int sectionSyntaxIndicator;
	protected int sectionLength;
	protected int programNumber;
	protected int versionNumber;
	protected int currentNextIndicator;
	protected int sectionNumber;
	protected int lastSectionNumber;
	protected int pcrPid;
	protected int programInfoLength;
	protected int crc32;
	protected HashMap<Integer, ElementaryStream> rows = new HashMap<>();
	
		
	public int getPid() {
		return pid;
	}
	public void setPid(int pid) {
		this.pid = pid;
	}
	public int getTableId() {
		return tableId;
	}
	public void setTableId(int tableId) {
		this.tableId = tableId;
	}
	public int getSectionSyntaxIndicator() {
		return sectionSyntaxIndicator;
	}
	public void setSectionSyntaxIndicator(int sectionSyntaxIndicator) {
		this.sectionSyntaxIndicator = sectionSyntaxIndicator;
	}
	public int getSectionLength() {
		return sectionLength;
	}
	public void setSectionLength(int sectionLength) {
		this.sectionLength = sectionLength;
	}
	public int getProgramNumber() {
		return programNumber;
	}
	public void setProgramNumber(int programNumber) {
		this.programNumber = programNumber;
	}
	public int getVersionNumber() {
		return versionNumber;
	}
	public void setVersionNumber(int versionNumber) {
		this.versionNumber = versionNumber;
	}
	public int getCurrentNextIndicator() {
		return currentNextIndicator;
	}
	public void setCurrentNextIndicator(int currentNextIndicator) {
		this.currentNextIndicator = currentNextIndicator;
	}
	public int getSectionNumber() {
		return sectionNumber;
	}
	public void setSectionNumber(int sectionNumber) {
		this.sectionNumber = sectionNumber;
	}
	public int getLastSectionNumber() {
		return lastSectionNumber;
	}
	public void setLastSectionNumber(int lastSectionNumber) {
		this.lastSectionNumber = lastSectionNumber;
	}
	public int getPcrPid() {
		return pcrPid;
	}
	public void setPcrPid(int pcrPid) {
		this.pcrPid = pcrPid;
	}
	public int getProgramInfoLength() {
		return programInfoLength;
	}
	public void setProgramInfoLength(int programInfoLength) {
		this.programInfoLength = programInfoLength;
	}
	public int getCrc32() {
		return crc32;
	}
	public void setCrc32(int crc32) {
		this.crc32 = crc32;
	}
		
	public ProgramMapTable(int programNumber, int pid) {
		this.programNumber = programNumber;
		this.pid = pid;
	}
	
	public boolean elementaryStreamExists(int pid) {
		return this.rows.containsKey(pid);
	}
	
	public void addElementaryStream(int pid, int streamType) {
		this.rows.put(pid, new ElementaryStream(pid, streamType));
	}
	
	
}
