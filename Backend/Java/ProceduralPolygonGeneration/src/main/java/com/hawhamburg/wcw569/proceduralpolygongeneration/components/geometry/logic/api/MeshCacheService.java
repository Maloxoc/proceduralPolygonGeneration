package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;

import java.util.List;

/**
 * API for Mesh-Caching related tasks
 */
public interface MeshCacheService {
    /**
     * Stores a given mesh into the cache
     * @param mesh the mesh to store
     * @param typeDescriptors a list of hierarchical descriptors. TODO: find a solution on how to to enforce substring patterns
     */
    void saveMesh(HalfEdgeMesh mesh, String... typeDescriptors);

    /**
     * Clears the cache completely
     */
    void flushCache();

    /**
     * Collects all Meshes of a specific descriptor
     * @param typeDescriptors the descriptors to collect
     * @return a list of all stored meshes matching the descriptor
     */
    List<HalfEdgeMesh> getMeshesOfType(String... typeDescriptors);
}
