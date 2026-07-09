package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.IdRegistryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdRegistryRepository extends JpaRepository<IdRegistryEntry, Long> {
    long getPointerById(long id);
    IdRegistryEntry getByDatatypeAndPointer(Datatypes datatype, long pointer);
}
