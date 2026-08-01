package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity.MeshCache;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.repo.MeshCacheRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.MeshCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of {@link MeshCacheService}
 */
@Service
class MeshCacheServiceImpl implements MeshCacheService {
    private final MeshCacheRepository meshCacheRepository;

    @Autowired
    public MeshCacheServiceImpl(MeshCacheRepository meshCacheRepository) {
        this.meshCacheRepository = meshCacheRepository;
    }

    @Override
    public void saveMesh(HalfEdgeMesh mesh, String... typeDescriptors) {
        MeshCache entry = new MeshCache(mesh, collectDescriptors(typeDescriptors));
        meshCacheRepository.save(entry);
    }

    @Override
    public void flushCache() {
        meshCacheRepository.deleteAll();
    }

    @Override
    public List<HalfEdgeMesh> getMeshesOfType(String... typeDescriptors) {
        List<MeshCache> entries = meshCacheRepository.
                findAllByTypeDescriptorStartingWithIgnoreCase(
                        collectDescriptors(typeDescriptors)
                );

        return entries.stream().map(MeshCache::getMesh).toList();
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
}
