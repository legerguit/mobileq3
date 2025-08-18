package com.mestdag.gestionpointsetudiants.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "forced_grade_table", 
        primaryKeys = {"evaluationId", "studentId"},
        indices = {@androidx.room.Index("evaluationId"), @androidx.room.Index("studentId")})
public class ForcedGrade {
    private long evaluationId;
    private long studentId;
    private double forcedNote;

    public long getEvaluationId() { return evaluationId; }
    public void setEvaluationId(long evaluationId) { this.evaluationId = evaluationId; }
    public long getStudentId() { return studentId; }
    public void setStudentId(long studentId) { this.studentId = studentId; }
    public double getForcedNote() { return forcedNote; }
    public void setForcedNote(double forcedNote) { this.forcedNote = forcedNote; }
}