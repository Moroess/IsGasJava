package com.example.isgas.model;

public class Consumer {
    private int id;
    private String code;          // Кол. филиала
    private String codeFlagman;   // Код филиала (скрытый)
    private String name;          // Наименование
    private String inn;           // ИНН
    private String kpp;           // КПП
    private String address;       // Адрес
    private String phone;         // Телефон

    // Конструктор
    public Consumer(int id, String code, String codeFlagman, String name, String inn, String kpp, String address, String phone) {
        this.id = id;
        this.code = code;
        this.codeFlagman = codeFlagman;
        this.name = name;
        this.inn = inn;
        this.kpp = kpp;
        this.address = address;
        this.phone = phone;
    }

    // Геттеры (обязательны для TableView)
    public int getId() { return id; }
    public String getCode() { return code; }
    public String getCodeFlagman() { return codeFlagman; }
    public String getName() { return name; }
    public String getInn() { return inn; }
    public String getKpp() { return kpp; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
}
