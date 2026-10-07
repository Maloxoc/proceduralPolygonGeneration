package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeMeshDTO;

import java.util.List;

/**
 * API for exposed Mesh-Caching related tasks
 */
public interface MeshCacheFacade {

    /**
     * Searches for the latest mesh with a descriptor
     * @param descriptor the descriptor
     * @return the latest Mesh stored under the descriptor or null, if none are available
     */
    HalfEdgeMeshDTO getLatestMesh(String descriptor);

    /**
     * Searches for a mesh with a descriptor
     * @param descriptor the descriptor
     * @param index the index of the mesh
     * @return the Mesh stored under the descriptor at the index.
     */
    HalfEdgeMeshDTO getMesh(int index, String descriptor);

    /**
     * Searches for the next possible sub-descriptors that can be queried given the start of an existing descriptor
     * @param subDescriptor the start of the descriptors to query
     * @return the possible following descriptors
     */
    List<String> getDescriptorsNext(String... subDescriptor);

    /**
     * Dumps the all stored meshes onto the disk. This operation clears the cache
     */
    void dump();
}
