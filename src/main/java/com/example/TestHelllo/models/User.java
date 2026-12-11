package com.example.TestHelllo.models;

public class User {
    private Integer id;
    private String name;
    private String group;


    public User() {}

    public User(Integer id, String name, String group) {
        this.id = id;
        this.name = name;
        this.group = group;
    }


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }
}