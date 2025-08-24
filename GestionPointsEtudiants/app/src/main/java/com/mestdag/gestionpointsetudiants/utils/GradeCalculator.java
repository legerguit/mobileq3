package com.mestdag.gestionpointsetudiants.utils;

import com.mestdag.gestionpointsetudiants.model.Evaluation;
import com.mestdag.gestionpointsetudiants.model.Note;
import java.util.List;

public class GradeCalculator {
    
    /**
     * Calcule la moyenne d'un étudiant pour une évaluation donnée
     * @param studentId ID de l'étudiant
     * @param evaluationId ID de l'évaluation
     * @param notes Liste des notes de l'étudiant
     * @return Moyenne arrondie au 0.5 près
     */
    public static double calculateStudentAverage(long studentId, long evaluationId, List<Note> notes) {
        
        // Chercher la note de l'étudiant pour cette évaluation
        for (Note note : notes) {
            if (note.getStudentId() == studentId && note.getEvaluationId() == evaluationId) {
                return GradeUtils.roundToHalf(note.getNote());
            }
        }
        
        return -1; // Pas de note
    }
    
    /**
     * Calcule la moyenne générale d'un étudiant pour un cours
     */
    public static double calculateCourseAverage(long studentId, List<Evaluation> evaluations, List<Note> allNotes) {
        if (evaluations.isEmpty()) return -1;
        
        double totalPoints = 0.0;
        int notesCount = 0;
        
        for (Evaluation evaluation : evaluations) {
            double note = calculateStudentAverage(studentId, evaluation.getId(), allNotes);
            if (note >= 0) {
                totalPoints += note;
                notesCount++;
            }
        }
        
        if (notesCount == 0) {
            return -1; // Pas de notes
        }
        
        return GradeUtils.roundToHalf(totalPoints / notesCount);
    }
    
    /**
     * Formate une moyenne pour l'affichage
     */
    public static String formatAverage(double average) {
        if (average < 0) {
            return "Pas de notes";
        }
        return GradeUtils.formatGrade(average) + "/20";
    }
}
