package com.agus757;

public class TransportStreamHeader {

    protected int syncByte;
    protected int transportErrorIndicator;
    protected int payloadUnitStartIndicator;
    protected int transportPriority;
    protected int pid;
    protected int transportScramblingControl;
    protected int acaptationFieldControl;
    protected int continuityCount;

    public int getSyncByte() {
        return syncByte;
    }

    public void setSyncByte(int syncByte) {
        this.syncByte = syncByte;
    }

    public int getTransportErrorIndicator() {
        return transportErrorIndicator;
    }

    public void setTransportErrorIndicator(int transportErrorIndicator) {
        this.transportErrorIndicator = transportErrorIndicator;
    }

    public int getPayloadUnitStartIndicator() {
        return payloadUnitStartIndicator;
    }

    public void setPayloadUnitStartIndicator(int payloadUnitStartIndicator) {
        this.payloadUnitStartIndicator = payloadUnitStartIndicator;
    }

    public int getTransportPriority() {
        return transportPriority;
    }

    public void setTransportPriority(int transportPriority) {
        this.transportPriority = transportPriority;
    }

    public int getPid() {
        return pid;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public int getTransportScramblingControl() {
        return transportScramblingControl;
    }

    public void setTransportScramblingControl(int transportScramblingControl) {
        this.transportScramblingControl = transportScramblingControl;
    }

    public int getAcaptationFieldControl() {
        return acaptationFieldControl;
    }

    public void setAcaptationFieldControl(int acaptationField) {
        this.acaptationFieldControl = acaptationField;
    }

    public int getContinuityCount() {
        return continuityCount;
    }

    public void setContinuityCount(int continuityCount) {
        this.continuityCount = continuityCount;
    }


}
