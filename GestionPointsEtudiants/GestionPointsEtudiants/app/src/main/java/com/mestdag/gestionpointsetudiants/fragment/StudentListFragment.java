package com.mestdag.gestionpointsetudiants.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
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
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;

public class StudentListFragment extends Fragment {
    private long classId;
    private String className;
    private AppDatabase database;
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private List<Student> studentList;
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_list, container, false);
        
        database = AppDatabase.getInstance(getContext());
        studentList = new ArrayList<>();
        
        // Récupérer les arguments passés depuis ClassListFragment
        if (getArguments() != null) {
            classId = getArguments().getLong("classId", -1);
            className = getArguments().getString("className", "");
            
            // Mettre à jour le titre pour afficher la classe sélectionnée
            TextView titleView = view.findViewById(R.id.tv_student_title);
            if (titleView != null) {
                titleView.setText("Étudiants du bloc " + className);
            }
        }
        
        // Configuration de la RecyclerView
        recyclerView = view.findViewById(R.id.recycler_students);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new StudentAdapter(studentList);
            recyclerView.setAdapter(adapter);
        }
        
        // Bouton d'ajout d'étudiant
        Button btnAddStudent = view.findViewById(R.id.btn_add_student);
        if (btnAddStudent != null) {
            btnAddStudent.setOnClickListener(v -> showAddStudentDialog());
        }
        
        loadStudents();
        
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
    
    private void showAddStudentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.ThemeOverlay_GestionPoints_Dialog);
        builder.setTitle("Ajouter un Étudiant");
        
        // Créer un layout pour le formulaire
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        
        final EditText matriculeInput = new EditText(getContext());
        matriculeInput.setHint("Matricule (ex: 123456)");
        matriculeInput.setTextColor(getResources().getColor(android.R.color.white));
        matriculeInput.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
        layout.addView(matriculeInput);
        
        final EditText nomInput = new EditText(getContext());
        nomInput.setHint("Nom");
        nomInput.setTextColor(getResources().getColor(android.R.color.white));
        nomInput.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
        layout.addView(nomInput);
        
        final EditText prenomInput = new EditText(getContext());
        prenomInput.setHint("Prénom");
        prenomInput.setTextColor(getResources().getColor(android.R.color.white));
        prenomInput.setHintTextColor(getResources().getColor(android.R.color.darker_gray));
        layout.addView(prenomInput);
        
        builder.setView(layout);
        
        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String matricule = matriculeInput.getText().toString().trim();
            String nom = nomInput.getText().toString().trim();
            String prenom = prenomInput.getText().toString().trim();
            
            if (matricule.isEmpty() || nom.isEmpty() || prenom.isEmpty()) {
                Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            } else {
                addStudent(matricule, nom, prenom);
            }
        });
        
        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    
    private void addStudent(String matricule, String nom, String prenom) {
        new Thread(() -> {
            try {
                // Vérifier si le matricule existe déjà
                Student existingStudent = database.studentDao().getStudentByMatricule(matricule);
                if (existingStudent != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Un étudiant avec ce matricule existe déjà!", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
                
                Student newStudent = new Student();
                newStudent.setMatricule(matricule);
                newStudent.setNom(nom);
                newStudent.setPrenom(prenom);
                newStudent.setClassId(classId);
                
                database.studentDao().insert(newStudent);
                
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Étudiant " + prenom + " " + nom + " ajouté avec succès!", Toast.LENGTH_SHORT).show();
                    loadStudents();
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Erreur lors de l'ajout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    
    private void loadStudents() {
        if (classId == -1) return;
        
        new Thread(() -> {
            try {
                List<Student> students = database.studentDao().getStudentsByClass(classId);
                getActivity().runOnUiThread(() -> {
                    studentList.clear();
                    studentList.addAll(students);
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
    
    private void deleteStudent(Student student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.ThemeOverlay_GestionPoints_Dialog);
        builder.setTitle("Supprimer l'étudiant");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer " + student.getPrenom() + " " + student.getNom() + " ?");
        
        builder.setPositiveButton("Supprimer", (dialog, which) -> {
            new Thread(() -> {
                try {
                    database.studentDao().delete(student);
                    
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Étudiant supprimé!", Toast.LENGTH_SHORT).show();
                        loadStudents();
                    });
                } catch (Exception e) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Erreur lors de la suppression: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            }).start();
        });
        
        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    
    // Adapter pour la RecyclerView des étudiants
    private class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
        private List<Student> students;
        
        public StudentAdapter(List<Student> students) {
            this.students = students;
        }
        
        @Override
        public StudentViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
            return new StudentViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(StudentViewHolder holder, int position) {
            Student student = students.get(position);
            holder.tvStudentName.setText(student.getPrenom() + " " + student.getNom());
            holder.tvStudentMatricule.setText("Matricule: " + student.getMatricule());
        }
        
        @Override
        public int getItemCount() {
            return students.size();
        }
        
        class StudentViewHolder extends RecyclerView.ViewHolder {
            TextView tvStudentName, tvStudentMatricule;
            Button btnDelete;
            LinearLayout studentInfoLayout;
            
            StudentViewHolder(View itemView) {
                super(itemView);
                tvStudentName = itemView.findViewById(R.id.tv_student_name);
                tvStudentMatricule = itemView.findViewById(R.id.tv_student_matricule);
                btnDelete = itemView.findViewById(R.id.btn_delete_student);
                studentInfoLayout = itemView.findViewById(R.id.student_info_layout);
                
                // Clic sur l'étudiant pour voir ses notes
                if (studentInfoLayout != null) {
                    studentInfoLayout.setOnClickListener(v -> {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            Student clickedStudent = students.get(position);
                            
                            // Naviguer vers les cours du bloc pour cet étudiant
                            Bundle args = new Bundle();
                            args.putLong("classId", classId);
                            args.putString("className", className);
                            args.putLong("studentId", clickedStudent.getId());
                            args.putString("studentName", clickedStudent.getPrenom() + " " + clickedStudent.getNom());
                            
                            Navigation.findNavController(v).navigate(R.id.action_student_list_to_course_list, args);
                            
                            Toast.makeText(getContext(), "Cours pour " + clickedStudent.getPrenom(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                
                // Bouton de suppression
                if (btnDelete != null) {
                    btnDelete.setOnClickListener(v -> {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            Student studentToDelete = students.get(position);
                            deleteStudent(studentToDelete);
                        }
                    });
                }
            }
        }
    }
}
