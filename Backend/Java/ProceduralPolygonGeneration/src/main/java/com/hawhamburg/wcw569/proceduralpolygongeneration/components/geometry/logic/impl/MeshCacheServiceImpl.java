package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity.MeshCache;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.repo.MeshCacheRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api.MeshCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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
    public void saveMesh(HalfEdgeMesh mesh, String typeDescriptor) {
        MeshCache entry = new MeshCache(mesh, typeDescriptor);
        meshCacheRepository.save(entry);
    }

    @Override
    public void flushCache() {
        meshCacheRepository.deleteAll();
    }

    @Override
    public List<HalfEdgeMesh> getMeshesOfType(String typeDescriptor) {
        List<MeshCache> entries = meshCacheRepository.
                findAllByTypeDescriptorStartingWithIgnoreCase(
                        typeDescriptor
                );

        return entries.stream().map(MeshCache::getMesh).toList();
    }

    @Override
    public List<String> getCompatibleDescriptors(String typeDescriptors) {
        if (typeDescriptors == null || typeDescriptors.isEmpty()) {
            return meshCacheRepository.findDistinctTypeDescriptors();
        }

        return meshCacheRepository.findDistinctTypeDescriptors(typeDescriptors);
    }

    @Override
    public List<String> getNextDescriptors(String typeDescriptors) {
        List<String> possibleDescriptors = this.getCompatibleDescriptors(typeDescriptors);

        return possibleDescriptors.stream()
                .map(
                        s -> {
                            s = s.toLowerCase();

                            int length = typeDescriptors.length();
                            s = s.substring(length);

                            while (s.startsWith(".")) s = s.substring(1);

                            int end = s.indexOf('.');
                            if (end == -1) end = s.length() - 1;
                            return s.substring(0, end + 1);
                        }
                )
                .distinct()
                .collect(Collectors.toList());
    }
}
