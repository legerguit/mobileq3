package com.mestdag.gestionpointsetudiants.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "course_table",
        indices = {@Index("className")})
public class Course {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String description;
    @NonNull
    private String className; // Le bloc auquel appartient ce cours (clé stable)

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    @NonNull
    public String getClassName() { return className; }
    public void setClassName(@NonNull String className) { this.className = className; }
}
