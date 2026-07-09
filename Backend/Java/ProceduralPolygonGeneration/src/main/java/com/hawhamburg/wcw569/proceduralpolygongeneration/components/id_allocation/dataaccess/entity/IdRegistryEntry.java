package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.common.datatype.Datatypes;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class IdRegistryEntry {
    @Id
    @GeneratedValue
    private long id;
    private Datatypes datatype;
    private long pointer;
}
