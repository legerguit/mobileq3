package com.mestdag.gestionpointsetudiants.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "student_table",
        indices = {@Index("className"), @Index(value = "matricule", unique = true)})
public class Student {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String matricule;
    private String nom;
    private String prenom;
    @NonNull
    private String className;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    @NonNull
    public String getClassName() { return className; }
    public void setClassName(@NonNull String className) { this.className = className; }
}
