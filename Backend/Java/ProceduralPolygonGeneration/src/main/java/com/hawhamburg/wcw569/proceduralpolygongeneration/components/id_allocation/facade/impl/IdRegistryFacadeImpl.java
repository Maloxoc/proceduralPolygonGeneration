package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.IdRegistryEntry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api.IdRegistryFacade;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.IdRegistryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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
        ids.parallelStream().forEach(id -> idMap.put(id, getPointer(id, Datatypes.IMAGE)));
        return idMap;
    }

    @Override
    @GetMapping(path = "/colors")
    public Map<Long, Long> getColorPointers(List<Long> ids) {
        Map<Long, Long> idMap = new HashMap<>();
        ids.parallelStream().forEach(id -> idMap.put(id, getPointer(id, Datatypes.COLOR)));
        return idMap;
    }

    @Override
    @GetMapping(path = "/edges")
    public Map<Long, Long> getEdgePointers(List<Long> ids) {
        Map<Long, Long> idMap = new HashMap<>();
        ids.parallelStream().forEach(id -> idMap.put(id, getPointer(id, Datatypes.EDGE)));
        return idMap;
    }
}
