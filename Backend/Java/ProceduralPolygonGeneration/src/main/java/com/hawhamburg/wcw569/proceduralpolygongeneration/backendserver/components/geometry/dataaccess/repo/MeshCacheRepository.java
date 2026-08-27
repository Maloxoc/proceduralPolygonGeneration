package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.MeshCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MeshCacheRepository extends JpaRepository<MeshCache, Long> {

    /**
     * Finds all Cached entries of a given descriptor type.
     * A descriptor type is a String and should consist of predefined substrings.
     * E.g.: "EdgeChain.Angle.Absolute"; "EdgeChain.Edge"
     * @param type the typeString
     * @return a list of all Entries matching the type string.
     */
    List<MeshCache> findAllByTypeDescriptorStartingWithIgnoreCase(String type);

    /**
     * Finds all distinct type-descriptors stored in the DB
     * @return a list of all distinct descriptors
     */
    @Query("SELECT DISTINCT c.typeDescriptor FROM MeshCache c")
    List<String> findDistinctTypeDescriptors();

    /**
     * Finds all distinct type-descriptors stored in the DB starting with a given sub-descriptor
     * @param prefix the sub-descriptor to search for
     * @return a list of all compatible descriptors
     */
    @Query("SELECT DISTINCT c.typeDescriptor " +
            "FROM MeshCache c " +
            "WHERE LOWER(c.typeDescriptor) " +
            "like LOWER(CONCAT(:prefix, '%'))"
    )
    List<String> findDistinctTypeDescriptors(@Param("prefix") String prefix);
}
