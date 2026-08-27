package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypePath;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api.MeshCacheFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Implementation of GeometryFacade. Exposes endpoints for Geometry-related tasks
 */
@Slf4j
@RestController
@RequestMapping("/cache/mesh")
class MeshCacheFacadeImpl implements MeshCacheFacade {
    private final MeshCacheService meshCacheService;

    @Autowired
    public MeshCacheFacadeImpl(MeshCacheService meshCacheService) {
        this.meshCacheService = meshCacheService;
    }

    @Override
    public void saveMesh(HalfEdgeMesh mesh, TypePath descriptor) {
        this.saveMesh(mesh, descriptor.toString());
    }

    @Override
    public void saveMesh(HalfEdgeMesh mesh, String descriptor) {
        this.meshCacheService.saveMesh(mesh, descriptor);
    }

    @Override
    @GetMapping
    public HalfEdgeMeshDTO getLatestMesh(@RequestBody String descriptor) {
        return this.meshCacheService.getMeshesOfType(descriptor).getLast().toDTO();
    }

    @Override
    @GetMapping(path = "{index}")
    public HalfEdgeMeshDTO getMesh(@PathVariable int index, @RequestBody String descriptor) {
        if (index < 0) return null;
        List<HalfEdgeMesh> meshes = this.meshCacheService.getMeshesOfType(descriptor);
        if (meshes.size() < index) return null;

        if (meshes.size() <= index) return meshes.getLast().toDTO();

        return meshes.get(index).toDTO();
    }

    @Override
    @GetMapping(path = "descriptors")
    public List<String> getDescriptors(@RequestBody String... subDescriptor) {
        return this.meshCacheService.getCompatibleDescriptors(collectDescriptors(subDescriptor));
    }

    @Override
    @GetMapping(path = "descriptors/next")
    public List<String> getDescriptorsNext(@RequestBody String... subDescriptor) {
        return this.meshCacheService.getNextDescriptors(collectDescriptors(subDescriptor));
    }

    @Override
    @DeleteMapping
    public void clearMeshCache() {
        this.meshCacheService.clearCache();
    }

    /**
     * Combines a list of hierarchical descriptors using a '.'
     * @param typeDescriptors the descriptors
     * @return the combined descriptor
     */
    private static String collectDescriptors(String... typeDescriptors) {
        StringBuilder desc = new StringBuilder();
        for (String typeDescriptor : typeDescriptors) {
            desc.append(typeDescriptor);
            desc.append(".");
        }
        desc.deleteCharAt(desc.length() - 1);
        return desc.toString();
    }

    @ExceptionHandler(NoSuchElementException.class)
    private HalfEdgeMeshDTO handleNoSuchElementException(){
        return new HalfEdgeMeshDTO();
    }
}
