package com.mestdag.gestionpointsetudiants.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.mestdag.gestionpointsetudiants.R;
import com.mestdag.gestionpointsetudiants.database.AppDatabase;
import com.mestdag.gestionpointsetudiants.model.Student;
import com.mestdag.gestionpointsetudiants.model.Note;
import com.mestdag.gestionpointsetudiants.utils.GradeUtils;
import com.mestdag.gestionpointsetudiants.utils.GradeCalculator;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;
import androidx.navigation.Navigation;

public class NoteEntryFragment extends Fragment {
    private long evaluationId;
    private String evaluationName;
    private double evaluationMaxPoints;
    private AppDatabase database;
    private RecyclerView recyclerView;
    private StudentGradeAdapter adapter;
    private List<StudentGradeInfo> studentGradeList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_note_entry, container, false);

        database = AppDatabase.getInstance(getContext());
        studentGradeList = new ArrayList<>();

        // Récupérer les arguments
        if (getArguments() != null) {
            evaluationId = getArguments().getLong("evaluationId", -1);
            evaluationName = getArguments().getString("evaluationName", "");
            evaluationMaxPoints = getArguments().getDouble("evaluationMaxPoints", 20.0);

            TextView titleView = view.findViewById(R.id.tv_note_title);
            if (titleView != null) {
                titleView.setText("Notes - " + evaluationName + " (/" + (int)evaluationMaxPoints + ")");
            }
        }

        // Configuration RecyclerView
        recyclerView = view.findViewById(R.id.recycler_student_grades);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new StudentGradeAdapter(studentGradeList);
            recyclerView.setAdapter(adapter);
        }

        loadStudentGrades();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Logique pour gérer le retour
                Navigation.findNavController(view).navigateUp();
            }
        });
    }

    private void loadStudentGrades() {
        new Thread(() -> {
            try {
                // Récupérer tous les étudiants de toutes les classes (pour simplifier)
                List<Student> allStudents = database.studentDao().getAllStudents();
                
                List<StudentGradeInfo> gradeInfos = new ArrayList<>();
                for (Student student : allStudents) {
                    StudentGradeInfo info = new StudentGradeInfo();
                    info.student = student;
                    
                    // Chercher si une note existe déjà pour cet étudiant dans cette évaluation
                    // Pour simplifier, on assume que la clé primaire de Note est evaluationId + studentId
                    info.currentGrade = -1; // -1 = pas de note
                    
                    gradeInfos.add(info);
                }

                getActivity().runOnUiThread(() -> {
                    studentGradeList.clear();
                    studentGradeList.addAll(gradeInfos);
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Erreur lors du chargement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showGradeDialog(StudentGradeInfo studentInfo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.ThemeOverlay_GestionPoints_Dialog);
        builder.setTitle("Note pour " + studentInfo.student.getPrenom() + " " + studentInfo.student.getNom());

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText gradeInput = new EditText(getContext());
        gradeInput.setHint("Note (0 à " + (int)evaluationMaxPoints + ") - arrondie au 0.5");
        gradeInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        gradeInput.setTextColor(getResources().getColor(android.R.color.white));
        gradeInput.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
        
        if (studentInfo.currentGrade >= 0) {
            gradeInput.setText(GradeUtils.formatGrade(studentInfo.currentGrade));
        }
        
        layout.addView(gradeInput);

        TextView helpText = new TextView(getContext());
        helpText.setText("Exemples: 15, 15.5, 16, 16.5, etc.");
        helpText.setTextSize(12);
        helpText.setTextColor(getResources().getColor(android.R.color.darker_gray));
        layout.addView(helpText);

        builder.setView(layout);

        builder.setPositiveButton("Enregistrer", (dialog, which) -> {
            String gradeStr = gradeInput.getText().toString().trim();
            
            if (gradeStr.isEmpty()) {
                Toast.makeText(getContext(), "Veuillez entrer une note", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    double grade = Double.parseDouble(gradeStr);
                    
                    if (!GradeUtils.isValidGrade(grade, evaluationMaxPoints)) {
                        Toast.makeText(getContext(), "Note invalide (0 à " + (int)evaluationMaxPoints + ")", Toast.LENGTH_SHORT).show();
                    } else if (!GradeUtils.isValidGradeFormat(gradeStr)) {
                        Toast.makeText(getContext(), "Format invalide. Utilisez des multiples de 0.5", Toast.LENGTH_SHORT).show();
                    } else {
                        saveGrade(studentInfo, grade);
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Format de note invalide", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());
        
        if (studentInfo.currentGrade >= 0) {
            builder.setNeutralButton("Supprimer", (dialog, which) -> {
                deleteGrade(studentInfo);
            });
        }
        
        builder.show();
    }

    private void saveGrade(StudentGradeInfo studentInfo, double grade) {
        new Thread(() -> {
            try {
                Note note = new Note();
                note.setEvaluationId(evaluationId);
                note.setStudentId(studentInfo.student.getId());
                note.setNote(grade); // Sauvegardé avec précision, arrondi pour affichage

                // Insérer ou mettre à jour la note
                database.noteDao().insertOrUpdate(note);

                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Note enregistrée: " + GradeUtils.formatGrade(grade), Toast.LENGTH_SHORT).show();
                    studentInfo.currentGrade = grade;
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Erreur lors de l'enregistrement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void deleteGrade(StudentGradeInfo studentInfo) {
        new Thread(() -> {
            try {
                database.noteDao().deleteByEvaluationAndStudent(evaluationId, studentInfo.student.getId());

                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Note supprimée", Toast.LENGTH_SHORT).show();
                    studentInfo.currentGrade = -1;
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Erreur lors de la suppression: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    // Classe pour associer étudiant et note
    private static class StudentGradeInfo {
        Student student;
        double currentGrade = -1; // -1 = pas de note
    }

    // Adapter pour les notes des étudiants
    private class StudentGradeAdapter extends RecyclerView.Adapter<StudentGradeAdapter.StudentGradeViewHolder> {
        private List<StudentGradeInfo> studentGrades;

        public StudentGradeAdapter(List<StudentGradeInfo> studentGrades) {
            this.studentGrades = studentGrades;
        }

        @Override
        public StudentGradeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_grade, parent, false);
            return new StudentGradeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(StudentGradeViewHolder holder, int position) {
            StudentGradeInfo info = studentGrades.get(position);
            holder.tvStudentName.setText(info.student.getPrenom() + " " + info.student.getNom());
            holder.tvStudentMatricule.setText("(" + info.student.getMatricule() + ")");
            
            if (info.currentGrade >= 0) {
                holder.tvCurrentGrade.setText(GradeUtils.formatGrade(info.currentGrade) + "/" + (int)evaluationMaxPoints);
                holder.tvCurrentGrade.setTextColor(getResources().getColor(android.R.color.white));
            } else {
                holder.tvCurrentGrade.setText("Pas de note");
                holder.tvCurrentGrade.setTextColor(getResources().getColor(android.R.color.darker_gray));
            }
        }

        @Override
        public int getItemCount() {
            return studentGrades.size();
        }

        class StudentGradeViewHolder extends RecyclerView.ViewHolder {
            TextView tvStudentName, tvStudentMatricule, tvCurrentGrade;
            LinearLayout studentLayout;

            StudentGradeViewHolder(View itemView) {
                super(itemView);
                tvStudentName = itemView.findViewById(R.id.tv_student_name_grade);
                tvStudentMatricule = itemView.findViewById(R.id.tv_student_matricule_grade);
                tvCurrentGrade = itemView.findViewById(R.id.tv_current_grade);
                studentLayout = itemView.findViewById(R.id.student_grade_layout);

                studentLayout.setOnClickListener(v -> {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        StudentGradeInfo studentInfo = studentGrades.get(position);
                        showGradeDialog(studentInfo);
                    }
                });
            }
        }
    }
}
