package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.dataaccess.entity.IdRegistryEntry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.facade.api.IdRegistryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.logic.api.IdRegistryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Implementation of IdRegistryFacade. Exposes endpoints for Registry-related tasks.
 * TODO: getPointer Methoden nicht mehr exposen, dafür den jeweiligen Controllern eine Methode hinzufügen
 */
@Slf4j
@RestController
@RequestMapping("/ids")
class IdRegistryFacadeImpl implements IdRegistryFacade {
    private final IdRegistryService idRegistryService;

    @Autowired
    public IdRegistryFacadeImpl(IdRegistryService idRegistryService) {
        this.idRegistryService = idRegistryService;
    }

    @Override
    public long registerEntry(long pointer, Datatypes datatype) {
        IdRegistryEntry entry = new IdRegistryEntry();
        entry.setPointer(pointer);
        entry.setDatatype(datatype);

        if (idRegistryService.isPointerRegistered(entry)) {
            return idRegistryService.getRegisteredPointer(entry);
        }
        return idRegistryService.register(entry);
    }

    @Override
    public long getPointer(long id, Datatypes datatype) {
        return idRegistryService.getEntry(id, datatype).getPointer();
    }

    @Override
    @GetMapping(path = "/images/{id}")
    public long getImagePointer(@PathVariable long id) {
        return getPointer(id, Datatypes.IMAGE);
    }

    @Override
    @GetMapping(path = "/colors/{id}")
    public long getColorPointer(@PathVariable long id) {
        return getPointer(id, Datatypes.COLOR);
    }

    @Override
    @GetMapping(path = "/edges/{id}")
    public long getEdgePointer(@PathVariable long id) {
        return getPointer(id, Datatypes.EDGE);
    }

    @Override
    @GetMapping(path = "/images")
    public Map<Long, Long> getImagePointers(@RequestBody List<Long> ids) {
        Map<Long, Long> idMap = new HashMap<>();
        ids.parallelStream().forEach(id -> idMap.put(id, getImagePointer(id)));
        return idMap;
    }

    @Override
    @GetMapping(path = "/colors")
    public Map<Long, Long> getColorPointers(List<Long> ids) {
        Map<Long, Long> idMap = new HashMap<>();
        ids.parallelStream().forEach(id -> idMap.put(id, getColorPointer(id)));
        return idMap;
    }

    @Override
    @GetMapping(path = "/edges")
    public Map<Long, Long> getEdgePointers(List<Long> ids) {
        Map<Long, Long> idMap = new HashMap<>();
        ids.parallelStream().forEach(id -> idMap.put(id, getEdgePointer(id)));
        return idMap;
    }

    @Override
    public void deleteEdges() {
        idRegistryService.deleteOfDatatype(Datatypes.EDGE);
    }
}
