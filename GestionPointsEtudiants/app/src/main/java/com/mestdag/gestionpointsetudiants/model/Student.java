package com.mestdag.gestionpointsetudiants.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "student_table", 
        indices = {@androidx.room.Index("classId")})
public class Student {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String matricule;
    private String nom;
    private String prenom;
    private long classId;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public long getClassId() { return classId; }
    public void setClassId(long classId) { this.classId = classId; }
}