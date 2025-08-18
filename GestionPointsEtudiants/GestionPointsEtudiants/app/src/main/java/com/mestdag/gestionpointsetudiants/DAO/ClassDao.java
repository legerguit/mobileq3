package com.mestdag.gestionpointsetudiants.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.OnConflictStrategy;
import com.mestdag.gestionpointsetudiants.model.ClassEntity;
import java.util.List;

@Dao
public interface ClassDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(ClassEntity classEntity);

    @Query("SELECT * FROM class_table")
    List<ClassEntity> getAllClasses();
    
    @androidx.room.Delete
    void delete(ClassEntity classEntity);
    
    @Query("DELETE FROM class_table WHERE id = :classId")
    void deleteById(long classId);

    @Query("SELECT * FROM class_table WHERE name = :name LIMIT 1")
    ClassEntity getByName(String name);
}
