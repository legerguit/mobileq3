package com.mestdag.gestionpointsetudiants.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.mestdag.gestionpointsetudiants.model.ForcedGrade;

@Dao
public interface ForcedGradeDao {
    @Insert
    void insert(ForcedGrade forcedGrade);

    @Query("SELECT * FROM forced_grade_table WHERE evaluationId = :evalId AND studentId = :studentId")
    ForcedGrade getForcedGrade(long evalId, long studentId);
}