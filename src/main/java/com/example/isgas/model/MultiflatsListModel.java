package com.example.isgas.model;

public class MultiflatsListModel {
    private int mfId;
    private String streetName;
    private String house;
    private String building;

    public MultiflatsListModel(int mfId, String streetName, String house, String building) {
        this.mfId = mfId;
        this.streetName = streetName;
        this.house = house;
        this.building = building;
    }

    public int getMfId() { return mfId; }
    public String getStreetName() { return streetName; }
    public String getHouse() { return house; }
    public String getBuilding() { return building; }
}