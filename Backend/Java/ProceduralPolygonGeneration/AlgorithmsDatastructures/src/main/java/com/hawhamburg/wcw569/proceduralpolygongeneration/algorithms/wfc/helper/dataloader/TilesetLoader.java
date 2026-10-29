package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Tile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Defines functions for loading Tilesets from an XML-file
 */
@PublicClass
public class TilesetLoader {
    private TilesetLoader() {   // No instantiation
    }

    /**
     * Loads the tileset defined in a file
     * @param path the path to the file
     * @return the tileset as a tuple of tiles and their name's relationships
     * @throws IOException if an error occurs while loading the file
     * @throws SAXException if an error occurs while parsing the file
     */
    @PublicMethod
    public static Tuple<List<Tile>, Map<String, Set<String>>> loadTiles(Path path) throws IOException, SAXException {
        String name = path.getFileName().toString();
        name = name.substring(0, name.lastIndexOf('.'));

        Element root = XMLHelper.getRoot(path.toFile());

        List<Tile> tiles = parseTiles(root);
        Map<String, Set<String>> neighbourMap = parseNeighbours(root);


        setMetaParameter(tiles, root, name);
        return new Tuple<>(tiles, neighbourMap);
    }

    /**
     * Parses all 'tiles' tags defined in an XML file
     * @param root the root element of the file
     * @return a list of all tiles defined in the root element
     */
    private static List<Tile> parseTiles(Element root) {
        List<Tile> tiles = new ArrayList<>();
        for (Element tileElements : XMLHelper.elements(root, "tiles")) {
            for (Element tileElement : XMLHelper.elements(tileElements, "tile")) {
                tiles.add(parseTile(tileElement));
            }
        }

        return tiles;
    }

    /**
     * parses a single 'tile' element
     * @param currentElement the tile element to parse
     * @return the tile defined by the element
     */
    private static Tile parseTile(Element currentElement) {
        Tile tile = new Tile();
        tile.setTileName(XMLHelper.get(currentElement, "name", "name"));
        tile.setSymmetry(XMLHelper.get(currentElement, "symmetry", Symmetry.NONE));
        tile.setWeight(XMLHelper.get(currentElement, "weight", 1.0));
        return tile;
    }

    /**
     * parses all 'neighbors' tags defined in an XML file
     * @param root the root element of the file
     * @return a Collection of tile-names and their possible right neighbors
     */
    private static Map<String, Set<String>> parseNeighbours(Element root) {
        Map<String, Set<String>> neighbourMap = new HashMap<>();
        for (Element neighboursElement : XMLHelper.elements(root, "neighbors")) {
            Map<String, List<String>> neighbours = parseNeighbourElement(neighboursElement);
            for (String leftNeighbour : neighbours.keySet()) {
                neighbourMap.putIfAbsent(leftNeighbour, new HashSet<>());
                neighbourMap.get(leftNeighbour).addAll(neighbours.get(leftNeighbour));
            }
        }

        return neighbourMap;
    }

    /**
     * parses a single 'neighbors' element
     * @param neighboursElement the 'neighbors' element to parse
     * @return all neighbors defined by the element
     */
    private static Map<String, List<String>> parseNeighbourElement(Element neighboursElement) {
        Map<String, List<String>> neighbours = new HashMap<>();

        List<Element> neighbourElements = XMLHelper.elements(neighboursElement, "neighbor");
        for (Element neighbourElement : neighbourElements) {
            String l = neighbourElement.getAttribute("left");
            String r = neighbourElement.getAttribute("right");

            neighbours.putIfAbsent(l, new ArrayList<>());
            neighbours.get(l).add(r);
        }

        return neighbours;
    }

    /**
     * sets the meta-parameters of a tile used to determine the correct handling of the tiles
     * @param tiles the tiles to set the parameters for
     * @param root the root element
     * @param parentName the name the tiles should belong to.
     */
    private static void setMetaParameter(List<Tile> tiles, Element root, String parentName) {
        boolean unique = XMLHelper.get(root, "unique", false);
        for (Tile tile : tiles) {
            tile.setUniqueField(unique);
            tile.setParentName(parentName);
        }
    }
}
