# Starting the Project
1. .\mvnw.cmd package
2. java -jar target\ProceduralPolygonGeneration-0.0.1-SNAPSHOT.jar

## other useful tasks:
- test (runs the tests)
- clean (removes artifacts from previous builds)

## IMPORTANT NOTE:
- *Do NOT change the property value of image.format.filetype*

## Notes:
- Uses a port of the WaveFunctionCollapse Algorithm (https://github.com/mxgmn/WaveFunctionCollapse). See com/hawhamburg/wcw569/proceduralpolygongeneration/components/proceduralGeneration/logic/wfc/LICENSE for the license
- Uses the JGraphT Library due to the findings in this paper:
  @article{article,
  author = {Michail, Dimitrios and Kinable, Joris and Naveh, Barak and Sichi, John},
  year = {2020},
  month = {05},
  pages = {1-29},
  title = {JGraphT—A Java Library for Graph Data Structures and Algorithms},
  volume = {46},
  journal = {ACM Transactions on Mathematical Software},
  doi = {10.1145/3381449},
  link = https://dl.acm.org/doi/10.1145/3381449
  }