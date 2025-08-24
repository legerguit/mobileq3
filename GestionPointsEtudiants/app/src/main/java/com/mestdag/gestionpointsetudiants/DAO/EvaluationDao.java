package com.mestdag.gestionpointsetudiants.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.mestdag.gestionpointsetudiants.model.Evaluation;
import java.util.List;

@Dao
public interface EvaluationDao {
    @Insert
    void insert(Evaluation evaluation);

    @Query("SELECT * FROM evaluation_table WHERE id = :evaluationId")
    Evaluation getEvaluationById(long evaluationId);

    @Query("SELECT * FROM evaluation_table WHERE courseId = :courseId AND parentId = :parentId")
    List<Evaluation> getEvaluationsByCourseAndParent(long courseId, long parentId);
    
    @Query("SELECT * FROM evaluation_table WHERE courseId = :courseId")
    List<Evaluation> getEvaluationsByCourse(long courseId);

    @Query("SELECT EXISTS(SELECT 1 FROM evaluation_table WHERE parentId = :evalId)")
    boolean hasSubEvaluations(long evalId);
}