package com.agus757;

public class ProgramAssociationTableRow {
	
	protected int programNumber;
	protected int programMapPid;
	
	public ProgramAssociationTableRow(int programNumber, int pid) {
		this.programNumber = programNumber;
		this.programMapPid = pid;
	}
	
	public void setProgramNumber(int programNumber) {
		this.programNumber = programNumber;
	}
	
	public int getProgramNumber() {
		return this.programNumber;
	}
	
	public void setProgramMapPid(int programMapPid) {
		this.programMapPid = programMapPid;
	}
	
	public int getProgramMapPid() {
		return this.programMapPid;
	}
}
