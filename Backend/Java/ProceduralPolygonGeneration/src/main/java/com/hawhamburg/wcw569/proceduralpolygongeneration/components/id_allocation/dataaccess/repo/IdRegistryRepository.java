package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.IdRegistryEntry;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Data-access-layer for IdRegistryEntries. Is a JPA Repository.
 */
public interface IdRegistryRepository extends JpaRepository<IdRegistryEntry, Long> {
    /**
     * Queries the RegistryEntry by its datatype and its pointer.
     * @param datatype the datatype
     * @param pointer the pointer (ID of Entry in its own DB)
     * @return the RegistryEntry, if it exists, null otherwise
     */
    IdRegistryEntry getByDatatypeAndPointer(Datatypes datatype, long pointer);
}
