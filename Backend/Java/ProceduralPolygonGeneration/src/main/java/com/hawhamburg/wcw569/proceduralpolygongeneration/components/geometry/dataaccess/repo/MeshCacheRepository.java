package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.dataaccess.entity.MeshCache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeshCacheRepository extends JpaRepository<MeshCache, Long> {

    /**
     * Finds all Cached entries of a given descriptor type.
     * A descriptor type is a String and should consist of predefined substrings.
     * E.g.: "EdgeChain.Angle.Absolute"; "EdgeChain.Edge"
     * TODO: find out how to enforce substring patterns
     * @param type the typeString
     * @return a list of all Entries matching the type string.
     */
    List<MeshCache> findAllByTypeDescriptorStartingWithIgnoreCase(String type);
}
