package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IdRegistryFacade {
    long registerEntry(long pointer, Datatypes datatype);
    long getPointer(long id, Datatypes datatype);
    long getImagePointer(long id);
    long getColorPointer(long id);
    long getEdgePointer(long id);

    Map<Long, Long> getImagePointers(List<Long> ids);
    Map<Long, Long> getColorPointers(List<Long> ids);
    Map<Long, Long> getEdgePointers(List<Long> ids);
}
