# About
This directory contains the Backend-Server for the procedural polygon generation project.

## Starting the Server

### Requirements
To run the Project, you must satisfy the following requirements:
1. Java (26+ Recommended)
2. The Algorithms and Datastructures Package has been installed (see [Backend/Java/ProceduralPolygonGeneration/AlgorithmsDatastructures](../AlgorithmsDatastructures) for more information)

### Starting the Backend Server
1. `.\mvnw.cmd package`
2. `java -jar .\target\BackendServer-1.0.jar`

### Changing configurations
- If the default port (8080) is already occupied, a custom port can be specified via the "--server.port" argument. Example `java -jar .\target\BackendServer-1.0.jar --server.port=8000`
- Another default generator can be requested via the "--default.generator" argument. Example: `java -jar .\target\BackendServer-1.0.jar --default.generator=generator.linear.stepped.splitter`

### Starting in Debug Mode:
1. `.\mvnw.cmd package`
2. `java -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005 -jar .\target\BackendServer-1.0.jar`

A Java Debugger can then hook itself locally into the program via Port 5050

### other useful tasks:
- test (runs the tests)
- clean (removes artifacts from previous builds)

### Standalone-Version
This project heavily relies on SpringBoot as a means for communication with the Frontend. Since the actual algorithms and datastructures can exist without Spring, they are kept in a Standalone Library which can be accessed here: [Backend/Java/ProceduralPolygonGeneration/AlgorithmsDatastructures](../AlgorithmsDatastructures)

## THIRD-PARTY Libraries:
All third-party libraries will be listed here. Their licenses can be found in the directory "LICENSES".
Third-Party-Libraries used in this project:
- Spring Boot: LICENSES/Spring-Boot_LICENSE
- H2 Database: LICENSES/H2_LICENSE
- ProjectLombok: LICENSES/ProjectLombok_LICENSE
- JUnit: LICENSES/JUnit_LICENSE
