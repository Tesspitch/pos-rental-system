package com.tesspitch.pos_rental_system.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class Address {
    private String street;       // ที่อยู่ (ถนน / ซอย)
    private String subdistrict;  // ตำบล
    private String district;     // อำเภอ / เขต
    private String province;     // จังหวัด
    private String postalCode;   // รหัสไปรษณีย์
}
