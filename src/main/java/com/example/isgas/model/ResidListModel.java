package com.example.isgas.model;

public class ResidListModel {
    private int id;
    private String street;
    private String house;
    private String flat;
    private String fio; // Фамилия И.О.

    public ResidListModel(int id, String street, String house, String flat//, String fio
    ) {
        this.id = id;
        this.street = street;
        this.house = house;
        this.flat = flat;
     //   this.fio = fio;
    }

    // Геттеры для TableView
    public int getId() { return id; }
    public String getStreet() { return street; }
    public String getHouse() { return house; }
    public String getFlat() { return flat; }
    public String getFio() { return fio; }
}