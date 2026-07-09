package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.dataaccess.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Color {
    @Id
    @GeneratedValue
    private long id;

    private byte red;
    private byte green;
    private byte blue;
    private byte alpha;

    public Color() {
        this.red = 0;
        this.green = 0;
        this.blue = 0;
        this.alpha = 0;
    }

    public int getRGBA() {
        return (this.red << 24 & 0xff000000 |
                this.green << 16 & 0xff0000 |
                this.blue << 8 & 0xff00 |
                this.alpha & 0xff
        );
    }
}
