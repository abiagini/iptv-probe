# ProbeIPTV

ProbeIPTV is a Java-based application designed to analyze and monitor Multicast IPTV Transport Streams (MPEG-TS). It checks the health of the stream by looking into standard MPEG-TS parameters such as Continuity Counter, Sync Bytes, and the repetition rates of PAT (Program Association Table) and PMT (Program Map Table) tables, as well as calculating the bitrate of the stream.

## Features

*   **Multicast Stream Reception:** Listens to configured multicast groups and ports to receive UDP packets.
*   **MPEG-TS Parsing:** Parses Transport Stream headers, Adaptation Fields, and Payloads.
*   **Error Detection:**
    *   **Continuity Counter Errors:** Detects missing or out-of-sequence packets.
    *   **Sync Byte Errors:** Identifies loss of synchronization in the TS stream.
    *   **Table Repetition Errors:** Monitors the repetition rates of PAT and PMT tables and logs warnings if they exceed thresholds (e.g., 500ms).
*   **Bitrate Calculation:** Calculates and logs the bitrate (in Mbps) of the monitored stream.
*   **Multi-threading:** Can monitor multiple multicast streams concurrently using separate threads.
*   **Configurable:** Uses properties files (`config.properties` and `logging.properties`) for easy configuration of multicast groups, listening interfaces, logging, and application parameters.

## Project Structure

*   `src/com/agus757/`: Contains the Java source code.
    *   `Main.java`: The entry point of the application. Reads configurations and starts the analyzer threads.
    *   `TransportStreamAnalyzer.java`: The core logic for parsing and analyzing the MPEG-TS packets.
    *   `TransportStreamAnalyzerThread.java`: A thread wrapper for running the analyzer.
    *   `Multicast.java`: Handles the UDP multicast socket connection and packet reception.
    *   `MulticastConfig.java`: Configuration model for multicast streams.
    *   `TransportStreamHeader.java`, `AdaptationField.java`, `ProgramAssociationTable.java`, etc.: Models representing the various components of the MPEG-TS protocol.
    *   `Raspberry.java`: Simple configuration holder for a probe ID.

## Setup and Configuration

1.  **Prerequisites:** Java Runtime Environment (JRE) installed.
2.  **Configuration Files:**
    The application expects configuration files in the root directory (or as specified in `Main.java` if modified).
    *   `config.properties`: Define your network interface, multicast groups, and logging file.
    *   `logging.properties`: Standard Java logging configuration.
3.  **Compilation & Execution:**
    Compile the Java source files and run `com.agus757.Main`. Ensure the required properties files are in the working directory.

## Logging

ProbeIPTV uses `java.util.logging`. It logs standard information (like calculated bitrates) and warnings (for detected TS errors such as continuity errors, sync loss, PAT/PMT errors) to both the console and a specified log file (e.g., `logger.log`).