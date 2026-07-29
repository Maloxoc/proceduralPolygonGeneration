package com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.common.datatype.Datatypes;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.idAllocation.dataaccess.entity.IdRegistryEntry;

/**
 * API for global registry-related tasks
 */
public interface IdRegistryService {

    /**
     * registers an entry if it doesn't exist
     * @param entry the entry to register
     * @return the global ID of the new entry or if it already existed of the old entry
     */
    long register(IdRegistryEntry entry);

    /**
     * checks, if an entry is already registered (by pointer and datatype)
     * @param entry the entry to check
     * @return true, if it already exists
     */
    boolean isPointerRegistered(IdRegistryEntry entry);

    /**
     * returns the global ID to an already registered entry.
     * @param entry the entry to look for
     * @return the global ID to the pointer or -1 if it is not already registered
     */
    long getRegisteredPointer(IdRegistryEntry entry);

    /**
     * returns the Entry belonging to a global ID
     * @param id the global ID
     * @return the Entry, if it exists, null otherwise
     */
    IdRegistryEntry getEntry(long id);

    /**
     * returns the Entry belonging to a global ID with a datatype constraint.
     * @param id the global ID
     * @param datatype the datatype
     * @return the Entry, if it exists and has the correct datatype, null otherwise
     */
    IdRegistryEntry getEntry(long id, Datatypes datatype);

    /**
     * deletes all entries with a given datatype
     * @param datatype the datatype entries to delete
     */
    void deleteOfDatatype(Datatypes datatype);
}
