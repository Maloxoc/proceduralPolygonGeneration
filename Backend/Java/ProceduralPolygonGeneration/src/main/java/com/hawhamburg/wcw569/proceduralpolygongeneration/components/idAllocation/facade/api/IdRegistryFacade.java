package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.common.datatype.Datatypes;

import java.util.List;
import java.util.Map;

/**
 * API for exposed global id-registry tasks
 */
public interface IdRegistryFacade {

    /**
     * registers a new entry or returns the ID of an already registered entry if it already exists
     * @param pointer the ID of the Entry
     * @param datatype the datatype of the Entry
     * @return the ID of the Entry
     */
    long registerEntry(long pointer, Datatypes datatype);

    /**
     * returns the Pointer behind a global ID
     * @param id the global ID to query
     * @param datatype the expected type of the pointer
     * @return the pointer the id has stored or -1 if the id does not exist or the datatype is incorrect
     */
    long getPointer(long id, Datatypes datatype);

    /**
     * returns a pointer to an Image behind a global ID
     * @param id the ID to look for
     * @return the pointer the id has stored or -1 if the id does not exist or the pointer does not point to an image
     */
    long getImagePointer(long id);

    /**
     * returns a pointer to a Color behind a global ID
     * @param id the ID to look for
     * @return the pointer the id has stored or -1 if the id does not exist or the pointer does not point to a color
     */
    long getColorPointer(long id);

    /**
     * returns a pointer to an Edge behind a global ID
     * @param id the ID to look for
     * @return the pointer the id has stored or -1 if the id does not exist or the pointer does not point to an edge
     */
    long getEdgePointer(long id);

    /**
     * resolves all IDs for images
     * @param ids the ids to resolve
     * @return a mapping of global IDs to pointers
     */
    @SuppressWarnings("unused")
    Map<Long, Long> getImagePointers(List<Long> ids);

    /**
     * resolves all IDs for colors
     * @param ids the ids to resolve
     * @return a mapping of global IDs to pointers
     */
    @SuppressWarnings("unused")
    Map<Long, Long> getColorPointers(List<Long> ids);

    /**
     * resolves all IDs for edges
     * @param ids the ids to resolve
     * @return a mapping of global IDs to pointers
     */
    @SuppressWarnings("unused")
    Map<Long, Long> getEdgePointers(List<Long> ids);

    /**
     * deletes all entries marked as Edges
     */
    void deleteEdges();
}
