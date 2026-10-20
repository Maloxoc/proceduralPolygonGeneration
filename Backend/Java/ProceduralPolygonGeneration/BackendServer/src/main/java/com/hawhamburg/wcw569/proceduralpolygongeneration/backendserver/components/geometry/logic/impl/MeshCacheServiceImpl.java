package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.Compressor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.MeshCache;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.repo.MeshCacheRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api.MeshCacheService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.paths.logic.api.PathService;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of {@link MeshCacheService}
 */
@Service
class MeshCacheServiceImpl implements MeshCacheService {
    private final static String DUMP_PREFIX = "MeshCacheDump";

    private final MeshCacheRepository meshCacheRepository;
    private final PathService pathService;

    @Autowired
    public MeshCacheServiceImpl(MeshCacheRepository meshCacheRepository, PathService pathService) {
        this.meshCacheRepository = meshCacheRepository;
        this.pathService = pathService;
    }

    @Override
    public void saveMesh(HalfEdgeMesh mesh, String typeDescriptor) {
        MeshCache entry = new MeshCache(mesh, typeDescriptor);
        this.meshCacheRepository.save(entry);
    }

    @Override
    public void clearCache() {
        this.meshCacheRepository.deleteAll();
    }

    @Override
    public List<HalfEdgeMesh> getMeshesOfType(String typeDescriptor) {
        List<MeshCache> entries = this.meshCacheRepository.
                findAllByTypeDescriptorStartingWithIgnoreCase(
                        typeDescriptor
                );

        return entries.stream().map(MeshCache::getMesh).toList();
    }

    @Override
    public List<String> getCompatibleDescriptors(String typeDescriptors) {
        if (typeDescriptors == null || typeDescriptors.isEmpty()) {
            return this.meshCacheRepository.findDistinctTypeDescriptors();
        }

        return this.meshCacheRepository.findDistinctTypeDescriptors(typeDescriptors);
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

                            int end = s.indexOf('.', 1);
                            if (end == -1) end = s.length() - 1;
                            return s.substring(0, end + 1);
                        }
                )
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public void dumpCache() throws IOException {
        List<MeshCache> entries = this.meshCacheRepository.findAll();
        if (entries.isEmpty()) return;

        Path tempDir = createTempDir();
        dumpEntries(entries, tempDir);
        Compressor.compress(tempDir, this.pathService.getZIPOutDirectory(), DUMP_PREFIX + this.pathService.getUniqueName());
    }

    /**
     * Creates a temporary directory
     * @return the temporary directory
     * @throws IOException if an error occurs while creating the directory
     */
    private static Path createTempDir() throws IOException {
        return Files.createTempDirectory(DUMP_PREFIX);
    }

    /**
     * Dumps the entries of the previously collected list into a file
     * @param entries the previously collected entries
     * @param tempDir the temporary directory to dump the entries into
     */
    private void dumpEntries(List<MeshCache> entries, Path tempDir) throws IOException {
        Map<String, Integer> descriptorToAmount = new HashMap<>();
        for (MeshCache entry : entries) {
            String descriptorPath = entry.getTypeDescriptor();
            int currentIndex = descriptorToAmount.compute(descriptorPath, (k, v) -> v == null ? 0 : v + 1);

            dumpEntry(tempDir, descriptorPath, currentIndex, entry.getSerializedMesh());
        }
    }

    /**
     * Dumps a serialized {@link HalfEdgeMesh} to a temporary directory
     * @param tempDir the temporary directory
     * @param descriptorPath the descriptor that was associated with the mesh
     * @param currentIndex how the file should be called
     * @param serializedMesh the byte-data of the mesh
     */
    private void dumpEntry(Path tempDir, String descriptorPath, int currentIndex, byte[] serializedMesh) throws IOException {
        descriptorPath = descriptorPath.replace('.', File.separatorChar);

        if (!this.pathService.isSafe(Path.of(descriptorPath))) throw new IOException("Invalid descriptor: " + descriptorPath);

        Path combinedPath = tempDir.resolve(descriptorPath);
        Files.createDirectories(combinedPath);
        File file = combinedPath.resolve("%d.mesh".formatted(currentIndex)).toFile();
        try (FileOutputStream fos = new FileOutputStream(file)){
            fos.write(serializedMesh);
        }
    }
}
