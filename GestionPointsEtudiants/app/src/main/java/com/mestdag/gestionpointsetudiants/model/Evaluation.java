package com.mestdag.gestionpointsetudiants.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "evaluation_table", 
        indices = {@androidx.room.Index("parentId"), @androidx.room.Index("courseId")})
public class Evaluation {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long parentId; // 0 si pas de parent
    private long courseId; // Le cours auquel appartient cette évaluation
    private String name;
    private double pointsMax;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getParentId() { return parentId; }
    public void setParentId(long parentId) { this.parentId = parentId; }
    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPointsMax() { return pointsMax; }
    public void setPointsMax(double pointsMax) { this.pointsMax = pointsMax; }
}