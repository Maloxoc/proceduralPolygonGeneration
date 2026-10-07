package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;

import java.io.IOException;
import java.util.List;

/**
 * API for Mesh-Caching related tasks
 */
public interface MeshCacheService {
    /**
     * Stores a given mesh into the cache
     * @param mesh the mesh to store
     * @param typeDescriptor a hierarchical descriptor.
     */
    void saveMesh(HalfEdgeMesh mesh, String typeDescriptor);

    /**
     * Clears the cache completely
     */
    void clearCache();

    /**
     * Collects all Meshes of a specific descriptor
     * @param typeDescriptor the descriptors to collect
     * @return a list of all stored meshes matching the descriptor
     */
    List<HalfEdgeMesh> getMeshesOfType(String typeDescriptor);

    /**
     * Searches for type descriptors compatible with a given sub-descriptor
     * @param typeDescriptor the sub-descriptor
     * @return a list of all compatible type-descriptors
     */
    List<String> getCompatibleDescriptors(String typeDescriptor);

    /**
     * Searches for the next possible sub-descriptors
     * @param typeDescriptor the sub-descriptor to search the next descriptors for
     * @return a list of all possible following descriptors
     */
    List<String> getNextDescriptors(String typeDescriptor);

    /**
     * Dumps the all stored meshes onto the disk.
     */
    void dumpCache() throws IOException;
}
