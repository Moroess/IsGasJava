package com.example.isgas.model;

import java.time.LocalDate;

public class Resid {
    private String street;
    private String house;
    private String kr;
    private String flat;
    private Integer liversNo;
    private Integer districtId;
    private Integer livdistrictId;
    private String postIndex;
    private LocalDate startupDate;

    // Конструктор
    public Resid(String street, String house, String kr, String flat,
                         Integer liversNo, Integer districtId, Integer livdistrictId,
                         String postIndex, LocalDate startupDate) {
        this.street = street;
        this.house = house;
        this.kr = kr;
        this.flat = flat;
        this.liversNo = liversNo;
        this.districtId = districtId;
        this.livdistrictId = livdistrictId;
        this.postIndex = postIndex;
        this.startupDate = startupDate;
    }

    // Геттеры (нужны для JavaFX)
    public String getStreet() { return street; }
    public String getHouse() { return house; }
    public String getKr() { return kr; }
    public String getFlat() { return flat; }
    public Integer getLiversNo() { return liversNo; }
    public Integer getDistrictId() { return districtId; }
    public Integer getLivdistrictId() { return livdistrictId; }
    public String getPostIndex() { return postIndex; }
    public LocalDate getStartupDate() { return startupDate; }
}