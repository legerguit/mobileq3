package com.mestdag.gestionpointsetudiants.utils;

import com.mestdag.gestionpointsetudiants.model.Evaluation;
import com.mestdag.gestionpointsetudiants.model.Note;
import com.mestdag.gestionpointsetudiants.model.ForcedGrade;
import java.util.List;

public class GradeCalculator {
    
    /**
     * Calcule la moyenne d'un étudiant pour une évaluation donnée
     * @param studentId ID de l'étudiant
     * @param evaluationId ID de l'évaluation
     * @param notes Liste des notes de l'étudiant
     * @param forcedGrades Notes forcées éventuelles
     * @param subEvaluations Sous-évaluations pour le calcul pondéré
     * @return Moyenne arrondie au 0.5 près
     */
    public static double calculateStudentAverage(long studentId, long evaluationId, 
                                               List<Note> notes, List<ForcedGrade> forcedGrades, 
                                               List<Evaluation> subEvaluations) {
        
        // Vérifier s'il y a une note forcée
        for (ForcedGrade forced : forcedGrades) {
            if (forced.getStudentId() == studentId && forced.getEvaluationId() == evaluationId) {
                return GradeUtils.roundToHalf(forced.getForcedNote());
            }
        }
        
        // Si pas de sous-évaluations, retourner la note directe
        if (subEvaluations.isEmpty()) {
            for (Note note : notes) {
                if (note.getStudentId() == studentId && note.getEvaluationId() == evaluationId) {
                    return GradeUtils.roundToHalf(note.getNote());
                }
            }
            return -1; // Pas de note
        }
        
        // Calcul pondéré des sous-évaluations
        double totalWeightedPoints = 0.0;
        double totalMaxPoints = 0.0;
        int notesCount = 0;
        
        for (Evaluation subEval : subEvaluations) {
            for (Note note : notes) {
                if (note.getStudentId() == studentId && note.getEvaluationId() == subEval.getId()) {
                    // Normaliser la note sur 20 puis pondérer
                    double normalizedNote = (note.getNote() / subEval.getPointsMax()) * 20.0;
                    totalWeightedPoints += normalizedNote * subEval.getPointsMax();
                    totalMaxPoints += subEval.getPointsMax();
                    notesCount++;
                    break;
                }
            }
        }
        
        if (notesCount == 0 || totalMaxPoints == 0) {
            return -1; // Pas de notes
        }
        
        double average = totalWeightedPoints / totalMaxPoints;
        return GradeUtils.roundToHalf(average);
    }
    
    /**
     * Calcule la moyenne générale d'un étudiant pour un cours
     */
    public static double calculateCourseAverage(long studentId, List<Evaluation> mainEvaluations,
                                               List<Note> allNotes, List<ForcedGrade> forcedGrades,
                                               List<Evaluation> allSubEvaluations) {
        if (mainEvaluations.isEmpty()) return -1;
        
        double totalWeightedPoints = 0.0;
        double totalMaxPoints = 0.0;
        int evaluationsWithNotes = 0;
        
        for (Evaluation mainEval : mainEvaluations) {
            if (mainEval.getParentId() == 0) { // Évaluation principale seulement
                // Trouver les sous-évaluations de cette évaluation
                List<Evaluation> subEvals = new java.util.ArrayList<>();
                for (Evaluation sub : allSubEvaluations) {
                    if (sub.getParentId() == mainEval.getId()) {
                        subEvals.add(sub);
                    }
                }
                
                double evalAverage = calculateStudentAverage(studentId, mainEval.getId(), 
                                                           allNotes, forcedGrades, subEvals);
                
                if (evalAverage >= 0) {
                    totalWeightedPoints += evalAverage * mainEval.getPointsMax();
                    totalMaxPoints += mainEval.getPointsMax();
                    evaluationsWithNotes++;
                }
            }
        }
        
        if (evaluationsWithNotes == 0 || totalMaxPoints == 0) {
            return -1; // Pas de notes
        }
        
        return GradeUtils.roundToHalf(totalWeightedPoints / totalMaxPoints);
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
