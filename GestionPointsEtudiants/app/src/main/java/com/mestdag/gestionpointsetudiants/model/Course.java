package com.mestdag.gestionpointsetudiants.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "course_table",
        indices = {@androidx.room.Index("classId")})
public class Course {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String description;
    private long classId; // Le bloc auquel appartient ce cours

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public long getClassId() { return classId; }
    public void setClassId(long classId) { this.classId = classId; }
}
