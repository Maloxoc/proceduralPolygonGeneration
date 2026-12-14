# About
This directory contains the Frontend for the procedural polygon generation project.

## Starting the Frontend

### Requirements
To run the Project, you must satisfy the following requirements:
1. Godot Engine (4.7 Recommended) installed. [Official Website](https://godotengine.org/download)

### Importing the Project
This has to be done before starting the frontend
1. Open the Godot Engine Editor
2. Select *Import* in the Project Manager
3. Navigate to the directory containing this file
4. Select the `project.godot` file
5. Click *Import & Edit*

You may need to trust the imported project

### Starting the Frontend
Once the project is imported:
1. Open the Godot Engine Editor
2. Select the Project *proceduralPolygonGeneration*
3. Wait for the editor to finish importing resources
4. Press the *Play* button in the top-right corner (shortcut: F5)

### Setting a different port
The default port is 8080 and the frontend tries to reach the server via localhost.
To change these defaults, you can set the command line arguments "--port" and "--host". Example: "--port=8000 --host=127.0.0.1".

To set command line arguments in the Godot Engine Editor, follow these steps:
1. Follow steps 1 - 3 of **Starting the Frontend**
2. Click on "Debug" in the top left corner
3. Select "Customize Run Instances..."
4. Specify the arguments in the "Main Run Args" field
5. Follow step 4 of **Starting the Frontend**



### Starting in Debug Mode:
If you are starting the project in the Godot Editor, it is in Debug mode automatically

## License
The Godot License can be found in the *Godot_LICENSE* file. Alternatively, it can be read on [the official site](https://godotengine.org/license/)

This project uses [GUT (Godot Unit Test)](https://github.com/bitwes/Gut/tree/main) to test some features. It's License can be found in [addons/gut/LICENSE.md](addons/gut/LICENSE.md)
