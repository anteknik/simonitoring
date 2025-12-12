
# ATM System Implementation Plan

## Goal Description
Create a comprehensive ATM monitoring system consisting of a Web Dashboard, ATM Controller (Java), ATM Simulator (Java), and an ATM Agent (Java Web Service) for OS-level commands and EJ retrieval.

## User Review Required
None so far.

## Proposed Changes

### Directory Structure
We will create the following directories in `d:/program/esp32/atm_system`:
- `atm-agent`
- `atm-simulator`
- `atm-controller`
- `atm-web`

### ATM Agent
**Technology**: Java (com.sun.net.httpserver for simplicity or Spring Boot)
**Functionality**:
- Expose REST API:
    - `POST /api/cmd/restart`: Executes `shutdown -r -t 0`
    - `GET /api/ej/download`: Returns a dummy EJ log file.

### ATM Simulator
**Technology**: Java
**Functionality**:
- socket client or HTTP client to communicate with Controller.
- Runs the ATM Agent in a separate thread or process.
- Simulates Registration (Online/Offline) and processing commands.

### ATM Controller
**Technology**: Java (Spring Boot)
**Functionality**:
- Socket Server / REST API to receive heartbeats from Simulator.
- REST API for the Web Monitoring App to fetch data and send commands.

### Monitoring Web App
**Technology**: HTML/JS (served by Controller or separate)
**Functionality**:
- Dashboard showing ATM status.
- Buttons for "Go In Service", "Go Out Service", "Download EJ", "Restart ATM".

## Verification Plan
### Automated Tests
- N/A for this prototype.

### Manual Verification
1. Start Controller.
2. Start Simulator (which starts Agent).
3. Open Web Dashboard.
4. Verify ATM shows as "Online".
5. Click "Download EJ" -> Verify file download.
6. Click "Restart" -> Verify Simulator logs the restart command execution.
