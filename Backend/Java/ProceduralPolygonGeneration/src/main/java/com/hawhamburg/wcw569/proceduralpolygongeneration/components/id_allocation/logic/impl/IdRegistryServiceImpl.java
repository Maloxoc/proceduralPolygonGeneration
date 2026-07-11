package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.impl;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity.IdRegistryEntry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.repo.IdRegistryRepository;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.logic.api.IdRegistryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementation of IdRegistryService
 */
@Service
class IdRegistryServiceImpl implements IdRegistryService {
    private final IdRegistryRepository idRegistryRepository;

    @Autowired
    public IdRegistryServiceImpl(IdRegistryRepository idRegistryRepository) {
        this.idRegistryRepository = idRegistryRepository;
    }

    @Override
    public long register(IdRegistryEntry entry) {
        IdRegistryEntry stored = idRegistryRepository.save(entry);
        return stored.getId();
    }

    @Override
    public boolean isPointerRegistered(IdRegistryEntry entry) {
        return getRegisteredPointer(entry) >= 0;
    }

    @Override
    public long getRegisteredPointer(IdRegistryEntry entry) {
        IdRegistryEntry stored = idRegistryRepository.getByDatatypeAndPointer(entry.getDatatype(), entry.getPointer());
        if (stored == null) {
            return -1;
        }
        return stored.getId();
    }

    @Override
    public IdRegistryEntry getEntry(long id) {
        Optional<IdRegistryEntry> entry = idRegistryRepository.findById(id);
        return entry.orElse(null);
    }

    @Override
    public IdRegistryEntry getEntry(long id, Datatypes datatype) {
        IdRegistryEntry entry = this.getEntry(id);
        if (entry == null || entry.getDatatype() != datatype) {
            return null;
        }
        return entry;
    }
}
