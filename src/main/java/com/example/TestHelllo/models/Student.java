package com.example.TestHelllo.models;

public class Student {
    private Integer id;
    private String name;
    private String group;
    private Integer course;

    public Student() {}

    public Student(Integer id, String name, String group, Integer course) {
        this.id = id;
        this.name = name;
        this.group = group;
        this.course = course;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }

    public Integer getCourse() { return course; }
    public void setCourse(Integer course) { this.course = course; }
}