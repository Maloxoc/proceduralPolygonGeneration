# Starting the Project
1. .\mvnw.cmd package
2. java -jar .\target\BackendServer-0.0.1-SNAPSHOT.jar

# TODO: DEPLOYMENT AUSPROBIEREN!

## other useful tasks:
- test (runs the tests)
- clean (removes artifacts from previous builds)

## IMPORTANT NOTE:
- *Do NOT change the property value of image.format.filetype*

## Standalone-Version
This project heavily relies on SpringBoot as a means for communication with the Frontend. Since the actual algorithms and datastructures can exist without Spring, they are kept in a Standalone Library which can be accessed here: <<Link einfügen>>

## THIRD-PARTY Libraries:
All third-party libraries will be listed here. Their licenses can be found in the directory "LICENSES".
Third-Party-Libraries used in this project:
- Uses a port of the WaveFunctionCollapse Algorithm (https://github.com/mxgmn/WaveFunctionCollapse). See LICENSES/WaveFunctionCollapse_LICENSE
- ojAlgo: LICENSES/ojAlgo_LICENSE
- Spring Boot: LICENSES/Spring-Boot_LICENSE
- H2 Database: LICENSES/H2_LICENSE
- ProjectLombok: LICENSES/ProjectLombok_LICENSE
- Jenetics: LICENSES/Jenetics_LICENSE

TODO: GODOT Lizenz hinzufügen, aber vermutlich besser im Frontend als hier
TODO: Eigene Lizenz hinzufügen