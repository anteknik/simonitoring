
# ATM Monitoring System Walkthrough

I have implemented the ATM Monitoring System with the following components:

1.  **ATM Agent (`atm-agent`)**: A Java Web Service running on the ATM.
2.  **ATM Simulator (`atm-simulator`)**: A Java application simulating the ATM hardware and logic.
3.  **ATM Controller (`atm-controller`)**: A Central Server (Java) that manages ATMs and serves the Web Dashboard.
4.  **ATM Web Dashboard (`atm-web`)**: A web interface to monitor and control ATMs.

## Component Details

### 1. ATM Agent (Java Web Service)
**File**: `d:/program/esp32/atm_system/atm-agent/src/AtmAgent.java`
-   **Purpose**: Exposes HTTP endpoints for OS-level operations and file retrieval.
-   **Key Features**:
    -   `POST /api/cmd/restart`: Executes Windows `shutdown -r -t 0` command.
    -   `GET /api/ej/download`: Returns the Electronic Journal (EJ) log file.

### 2. ATM Simulator
**File**: `d:/program/esp32/atm_system/atm-simulator/src/AtmSimulator.java`
-   **Purpose**: Simulates ATM behavior and connects to the Controller.
-   **Key Features**:
    -   Connects to Controller via TCP Socket (Port 8082).
    -   Sends Heartbeats/Status updates.
    -   Receives Commands: `GO_SERVICE`, `GO_OUT`, `RESTART`.
    -   **Real-world Note**: In a real ATM, the Simulator software would call the Agent for OS tasks. Here, the Simulator mimics this by listening to Controller commands and updating its state or printing the restart action.

### 3. ATM Controller
**File**: `d:/program/esp32/atm_system/atm-controller/src/AtmController.java`
-   **Purpose**: Central hub.
-   **Key Features**:
    -   **Socket Server (8082)**: Manages persistent connections with ATMs.
    -   **Web Server (8080)**: Serves the Dashboard (`index.html`) and HTTP API (`/api/command`) for the Web App.
    -   **Command Routing**: Relays commands from Web App -> ATM Simulator.

### 4. Web Dashboard
**File**: `d:/program/esp32/atm_system/atm-web/index.html`
-   **Purpose**: User Interface.
-   **Key Features**:
    -   Lists connected ATMs and their status (Online/Offline).
    -   Buttons: "In Service", "Out Service", "Download EJ", "Restart OS".
    -   **Download EJ**: Redirects browser to the Agent's URL directly (simulated).

## "Windows Command" Implementation for Restart
You asked how the Windows restart works efficiently.

**Implementation**:
In `AtmAgent.java` (and `AtmSimulator.java` for demonstration), we use:
```java
Runtime.getRuntime().exec("shutdown -r -t 0");
```

**How it works**:
1.  **Java Runtime**: `Runtime.getRuntime()` gives access to the JVM's interface with the OS.
2.  **`exec()`**: This method executes a string command as if you typed it in `cmd.exe`.
3.  **`shutdown`**: This is a built-in Windows utility.
    -   `-r`: Restart the computer.
    -   `-t 0`: Time delay of 0 seconds (immediate).
4.  **Result**: The OS receives the signal to reboot immediately, closing all applications.

## How to Run (Requires Java)

Since `java` was not found in your PATH, you need to compile and run these manually if you have JDK installed.

1.  **Compile**:
    ```powershell
    cd d:/program/esp32/atm_system
    javac atm-agent/src/AtmAgent.java
    javac atm-simulator/src/AtmSimulator.java
    javac atm-controller/src/AtmController.java
    ```

2.  **Run (3 separate terminals)**:
    -   **Terminal 1 (Controller)**:
        ```powershell
        java -cp atm-controller/src AtmController
        ```
    -   **Terminal 2 (Agent - Optional/Background)**:
        ```powershell
        java -cp atm-agent/src AtmAgent
        ```
    -   **Terminal 3 (Simulator)**:
        ```powershell
        java -cp atm-simulator/src AtmSimulator
        ```

3.  **Access Dashboard**: Open `http://localhost:8080` in your browser.
