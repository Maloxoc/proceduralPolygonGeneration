package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.IdRegistryEntry;

public interface IdRegistryService {
    long register(IdRegistryEntry entry);
    boolean isPointerRegistered(IdRegistryEntry entry);
    long getRegisteredPointer(IdRegistryEntry entry);
    IdRegistryEntry getEntry(long id);
    IdRegistryEntry getEntry(long id, Datatypes datatype);
}
