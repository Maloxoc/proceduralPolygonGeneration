package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity for ID registration. Stores global Pointers with unique ID
 */
@Entity
@Getter
@Setter
public class IdRegistryEntry {
    @Id
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.PUBLIC)         // All classes may see the global ID, which was used for an entry
    @GeneratedValue
    private long id;
    private Datatypes datatype;
    private long pointer;
}
