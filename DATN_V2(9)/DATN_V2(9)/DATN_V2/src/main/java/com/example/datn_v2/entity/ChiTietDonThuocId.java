// src/main/java/com/example/datn_v2/entity/ChiTietDonThuocId.java
package com.example.datn_v2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class ChiTietDonThuocId implements Serializable {

    @Column(name = "ID_DonThuoc")
    private Integer donThuocId;

    @Column(name = "ID_Thuoc")
    private Integer thuocId;
}
