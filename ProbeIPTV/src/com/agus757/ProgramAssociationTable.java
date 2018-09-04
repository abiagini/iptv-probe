package com.agus757;

import java.util.HashMap;

public class ProgramAssociationTable {

	protected static int pid = 0;
	
	protected int tableId;
	protected int sectionSyntaxIndicator;
	protected int sectionLength;
	protected int transportStreamId;
	protected int versionNumber;
	protected int currentNextIndicator;
	protected int sectionNumber;
	protected int lastSectionNumber;
	protected int crc32;
	
	protected HashMap<Integer, ProgramMapTable> rows = new HashMap<Integer, ProgramMapTable>();
	
	
	public boolean programExists(int pid) {
		return this.rows.containsKey(pid);
	}
	
	public void setProgram(int programNumber, int pid) {
		this.rows.put(pid, new ProgramMapTable(programNumber, pid));
	}
	
	public ProgramMapTable getProgramMapTable(int pid) {
		return this.rows.get(pid);
	}
	
	public void setTableId(int tableId) {
		this.tableId = tableId;
	}
	
	public int getTableId() {
		return this.tableId;
	}
	
	public void setSectionSyntaxIndicator(int sectionSyntaxIndicator) {
		this.sectionSyntaxIndicator = sectionSyntaxIndicator;
	} 
	
	public int getSectionSyntaxIndicator() {
		return this.sectionSyntaxIndicator;
	}
	
	public void setSectionLength(int sectionLength) {
		this.sectionLength = sectionLength;
	}
	
	public int getSectionLength() {
		return this.sectionLength;
	}
	
	public void setTransportStreamId(int transportStreamId) {
		this.transportStreamId = transportStreamId;
	}
	
	public int getTransportStreamId() {
		return this.transportStreamId;
	}
	
	public void getVersionNumber(int versionNumber) {
		this.versionNumber = versionNumber;
	}
	
	public int getVersionNumber() {
		return this.versionNumber;
	}
	
	public void setCurrentNextIndicatoru(int currentNextIndicator) {
		this.currentNextIndicator = currentNextIndicator;
	}
	
	public int getCurrentNextIndicator() {
		return this.currentNextIndicator;
	}
	
	public void setSectionNumber(int sectionNumber) {
		this.sectionNumber = sectionNumber;
	}
	
	public int getSectionNumber() {
		return this.sectionNumber;
	}
	
	public void setLastSectionNumber(int lastSectionNumber) {
		this.lastSectionNumber = lastSectionNumber;
	}
	
	public int getLastSectionNumber() {
		return this.lastSectionNumber;
	}
	
	public void setCrc32(int crc32) {
		this.crc32 = crc32;
	}
	
	public int getCrc32() {
		return this.crc32;
	}
	
}
