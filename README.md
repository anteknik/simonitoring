
# ATM Monitoring System

A comprehensive system for monitoring and controlling ATMs, featuring a Web Dashboard, Controller Server, ATM Simulator, and an ATM Agent for OS-level operations.

## Components
1.  **ATM Agent**: Java Web Service for "Download EJ" and "Restart OS" (Windows `shutdown` command).
2.  **ATM Simulator**: Java application simulating ATM hardware and connection to Controller.
3.  **ATM Controller**: Central server managing ATMs and responding to the Web Dashboard.
4.  **ATM Web Dashboard**: HTML/JS interface for monitoring status and sending commands.

## Documentation
-   [Implementation Plan](docs/implementation_plan.md)
-   [Walkthrough & Usage Guide](docs/walkthrough.md)

## Requirements
-   Java JDK 8+

## Quick Start
See `docs/walkthrough.md` for detailed instructions on compiling and running the system.
