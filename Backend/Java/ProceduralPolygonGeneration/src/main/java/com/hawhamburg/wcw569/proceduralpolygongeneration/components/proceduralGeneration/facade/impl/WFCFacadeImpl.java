package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype.CoordinateVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.exception.ImageNotAvailableException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Image;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.facade.api.WFCFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.ImageStoreService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.api.WFCService;
import lombok.extern.slf4j.Slf4j;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.DefaultUndirectedGraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/wfc")
public class WFCFacadeImpl implements WFCFacade {
    private static final CoordinateVertex<Long> invalidCoordinateVertex = new CoordinateVertex<>(-1, -1);
    private final WFCService wfcService;
    private final ImageStoreService imageStoreService;

    @Autowired
    public WFCFacadeImpl(WFCService wfcService, ImageStoreService imageStoreService) {
        this.wfcService = wfcService;
        this.imageStoreService = imageStoreService;
    }

    @Override
    public List<List<Long>> generateGridFromExample(List<List<Long>> inputGrid, int gridWidth, int gridHeight, boolean wrapX, boolean wrapY) {
        Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph = new DefaultUndirectedGraph<>(DefaultEdge.class);
        Graph<CoordinateVertex<Long>, DefaultEdge> outputGraph = new DefaultUndirectedGraph<>(DefaultEdge.class);

        for (int y = 0; y < gridHeight; y++) {
            CoordinateVertex<Long> last_added = new CoordinateVertex<>(0, y, inputGrid.get(y).getFirst());
            CoordinateVertex<Long> first_added = last_added;
            inputGraph.addVertex(last_added);

            for (int x = 1; x < gridWidth; x++) {
                CoordinateVertex<Long> added = new CoordinateVertex<>(x, y, inputGrid.get(y).get(x));
                inputGraph.addVertex(added);
                inputGraph.addEdge(last_added, added);
                last_added = added;
            }

            if (wrapX) inputGraph.addEdge(last_added, first_added);
        }

        if (wrapY){
            for (int x = 0; x < inputGrid.getFirst().size(); x++) {
                inputGraph.addEdge(new CoordinateVertex<>(x, 0), new CoordinateVertex<>(x, inputGrid.size() - 1));
            }
        }

        Graph<CoordinateVertex<Long>, DefaultEdge> generated;
        if (gridWidth <= 0 || gridHeight <= 0) {
            generated = generateFromExample(inputGraph);
            return graphToGrid(generated);
        }

        generated = generateFromExample(inputGraph, outputGraph);
        return graphToGrid(generated);
    }

    @Override
    public Graph<CoordinateVertex<Long>, DefaultEdge> generateFromExample(Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph, Graph<CoordinateVertex<Long>, DefaultEdge> outputGraph) {
        return null;
    }

    @Override
    public Graph<CoordinateVertex<Long>, DefaultEdge> generateFromExample(Graph<CoordinateVertex<Long>, DefaultEdge> inputGraph) {
        return null;
    }

    private List<List<Long>> graphToGrid(Graph<CoordinateVertex<Long>, DefaultEdge> generated) {
        List<List<Long>> result = new ArrayList<>();
        CoordinateVertex<Long> maxVertex = generated.vertexSet().stream().max(CoordinateVertex::compareTo).orElse(invalidCoordinateVertex);

        if (maxVertex.equals(invalidCoordinateVertex)) {
            return result;
        }

        for (int y = 0; y <= maxVertex.getY(); y++) {
            List<Long> list = new ArrayList<>();
            result.add(list);
            for (int x = 0; x <= maxVertex.getX(); x++) {
                list.add(null);
            }
        }

        generated.vertexSet().parallelStream().forEach(vertex -> {
            int x, y;

            x = vertex.getX();
            y = vertex.getY();
            result.get(y).set(x, vertex.getValue());
        });

        return result;
    }

    @Override
    @GetMapping("test/{imgName}")
    public boolean test(@PathVariable String imgName) {
        log.info("Testing WFC Facade");
        Image img = imageStoreService.getImage(imgName);
        if (img == null) throw new ImageNotAvailableException(imgName);
        return wfcService.test(img) && wfcService.test2();
    }

    @ExceptionHandler(ImageNotAvailableException.class)
    public boolean handleImageNotAvailableException(ImageNotAvailableException e) {
        log.warn(e.getMessage());
        return false;
    }

    /*
    private List<List<Long>> graphToGrid(Graph<CoordinateVertex<Long>, DefaultEdge> generated) {
    return generated.vertexSet().stream()
        .max(CoordinateVertex::compareTo)
        .map(maxVertex -> {
            int maxX = maxVertex.getX();
            int maxY = maxVertex.getY();

            // Initialize grid with nulls
            List<List<Long>> grid = IntStream.rangeClosed(0, maxY)
                .mapToObj(y -> IntStream.rangeClosed(0, maxX)
                    .mapToObj(x -> null)
                    .collect(Collectors.toList()))
                .collect(Collectors.toList());

            // Populate grid with vertex values
            generated.vertexSet().parallelStream().forEach(vertex ->
                grid.get(vertex.getY()).set(vertex.getX(), vertex.getValue())
            );

            return grid;
        })
        .orElse(Collections.emptyList());
}
     */
}
