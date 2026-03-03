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
import com.mestdag.gestionpointsetudiants.model.Course;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;
import android.util.Log;

public class CourseListFragment extends Fragment {
    private long classId;
    private String className;
    private AppDatabase database;
    private RecyclerView recyclerView;
    private CourseAdapter adapter;
    private List<Course> courseList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_course_list, container, false);

        database = AppDatabase.getInstance(getContext());
        courseList = new ArrayList<>();

        // Récupérer les arguments
        if (getArguments() != null) {
            classId = getArguments().getLong("classId", -1);
            className = getArguments().getString("className", "");

            TextView titleView = view.findViewById(R.id.tv_course_title);
            if (titleView != null) {
                titleView.setText("Cours du bloc " + className);
            }
        }

        // Configuration RecyclerView
        recyclerView = view.findViewById(R.id.recycler_courses);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new CourseAdapter(courseList);
            recyclerView.setAdapter(adapter);
        }

        // Bouton d'ajout
        Button btnAddCourse = view.findViewById(R.id.btn_add_course);
        if (btnAddCourse != null) {
            btnAddCourse.setOnClickListener(v -> showAddCourseDialog());
        }

        loadCourses();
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

    private void showAddCourseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Ajouter un Cours");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        layout.setBackgroundColor(getResources().getColor(R.color.light_gray_background));

        final EditText nameInput = new EditText(getContext());
        nameInput.setHint("Nom du cours (ex: Mathématiques, Français...)");
        nameInput.setTextColor(getResources().getColor(R.color.white));
        nameInput.setHintTextColor(getResources().getColor(R.color.gray_medium));
        nameInput.setBackground(getResources().getDrawable(R.drawable.card_background));
        nameInput.setPadding(12, 12, 12, 12);
        nameInput.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        nameInput.setFocusable(true);
        nameInput.setFocusableInTouchMode(true);
        nameInput.setClickable(true);
        layout.addView(nameInput);

        final EditText descInput = new EditText(getContext());
        descInput.setHint("Description (optionnel)");
        descInput.setTextColor(getResources().getColor(R.color.white));
        descInput.setHintTextColor(getResources().getColor(R.color.gray_medium));
        descInput.setBackground(getResources().getDrawable(R.drawable.card_background));
        descInput.setPadding(12, 12, 12, 12);
        descInput.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        descInput.setFocusable(true);
        descInput.setFocusableInTouchMode(true);
        descInput.setClickable(true);
        layout.addView(descInput);

        builder.setView(layout);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String name = nameInput.getText().toString().trim();
            String description = descInput.getText().toString().trim();

            // Validation du nom du cours
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Veuillez entrer un nom de cours", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (name.length() < 2) {
                Toast.makeText(getContext(), "Le nom du cours doit contenir au moins 2 caractères", Toast.LENGTH_SHORT).show();
                return;
            }

            // Si tout est valide, ajouter le cours
            addCourse(name, description);
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());
        
        AlertDialog dialog = builder.create();
        
        // Appliquer les styles aux boutons
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setBackgroundColor(getResources().getColor(R.color.blue_button));
            
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.white));
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setBackgroundColor(getResources().getColor(R.color.red_button));
        });
        
        dialog.show();
        
        // Donner le focus au premier champ de saisie
        nameInput.requestFocus();
    }

    private void addCourse(String name, String description) {
        if (getContext() == null || getActivity() == null) {
            Log.e("CourseListFragment", "Context ou Activity est null");
            return;
        }

        new Thread(() -> {
            try {
                Course newCourse = new Course();
                newCourse.setName(name);
                newCourse.setDescription(description != null ? description : "");
                newCourse.setClassId(classId);

                // Vérifier que la base de données est valide
                if (database != null && database.courseDao() != null) {
                    database.courseDao().insert(newCourse);

                    getActivity().runOnUiThread(() -> {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Cours '" + name + "' ajouté avec succès!", Toast.LENGTH_SHORT).show();
                            loadCourses();
                        }
                    });
                } else {
                    Log.e("CourseListFragment", "Base de données ou DAO non disponible");
                    getActivity().runOnUiThread(() -> {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Erreur: Base de données non disponible", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } catch (Exception e) {
                Log.e("CourseListFragment", "Erreur lors de l'ajout du cours", e);
                getActivity().runOnUiThread(() -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Erreur lors de l'ajout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    private void loadCourses() {
        if (classId == -1) {
            Log.w("CourseListFragment", "classId invalide: " + classId);
            return;
        }

        if (getContext() == null || getActivity() == null) {
            Log.e("CourseListFragment", "Context ou Activity est null");
            return;
        }

        new Thread(() -> {
            try {
                // Vérifier que la base de données est valide
                if (database != null && database.courseDao() != null) {
                    List<Course> courses = database.courseDao().getCoursesByClass(classId);
                    getActivity().runOnUiThread(() -> {
                        if (getContext() != null && courseList != null) {
                            courseList.clear();
                            courseList.addAll(courses);
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        }
                    });
                } else {
                    Log.e("CourseListFragment", "Base de données ou DAO non disponible");
                }
            } catch (Exception e) {
                Log.e("CourseListFragment", "Erreur lors du chargement des cours", e);
                getActivity().runOnUiThread(() -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Erreur lors du chargement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    private void deleteCourse(Course course) {
        if (getContext() == null || getActivity() == null) {
            Log.e("CourseListFragment", "Context ou Activity est null");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Supprimer le cours");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer le cours '" + course.getName() + "' ?");

        builder.setPositiveButton("Supprimer", (dialog, which) -> {
            new Thread(() -> {
                try {
                    // Vérifier que la base de données est valide
                    if (database != null && database.courseDao() != null) {
                        database.courseDao().delete(course);

                        getActivity().runOnUiThread(() -> {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Cours supprimé!", Toast.LENGTH_SHORT).show();
                                loadCourses();
                            }
                        });
                    } else {
                        Log.e("CourseListFragment", "Base de données ou DAO non disponible");
                        getActivity().runOnUiThread(() -> {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Erreur: Base de données non disponible", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Exception e) {
                    Log.e("CourseListFragment", "Erreur lors de la suppression du cours", e);
                    getActivity().runOnUiThread(() -> {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Erreur lors de la suppression: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }).start();
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // Adapter pour les cours
    private class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {
        private List<Course> courses;

        public CourseAdapter(List<Course> courses) {
            this.courses = courses;
        }

        @Override
        public CourseViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
            return new CourseViewHolder(view);
        }

        @Override
        public void onBindViewHolder(CourseViewHolder holder, int position) {
            Course course = courses.get(position);
            holder.tvCourseName.setText(course.getName());
            holder.tvCourseDesc.setText(course.getDescription().isEmpty() ? "Aucune description" : course.getDescription());
        }

        @Override
        public int getItemCount() {
            return courses.size();
        }

        class CourseViewHolder extends RecyclerView.ViewHolder {
            TextView tvCourseName, tvCourseDesc;
            Button btnDelete;
            LinearLayout courseInfoLayout;

            CourseViewHolder(View itemView) {
                super(itemView);
                tvCourseName = itemView.findViewById(R.id.tv_course_name);
                tvCourseDesc = itemView.findViewById(R.id.tv_course_desc);
                btnDelete = itemView.findViewById(R.id.btn_delete_course);
                courseInfoLayout = itemView.findViewById(R.id.course_info_layout);

                // Clic sur le cours pour voir les évaluations
                if (courseInfoLayout != null) {
                    courseInfoLayout.setOnClickListener(v -> {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            Course clickedCourse = courses.get(position);

                            Bundle args = new Bundle();
                            args.putLong("courseId", clickedCourse.getId());
                            args.putString("courseName", clickedCourse.getName());

                            try {
                                // Utiliser une approche plus sûre pour la navigation
                                if (getFragmentManager() != null) {
                                    Navigation.findNavController(requireView()).navigate(R.id.action_course_list_to_evaluation_list, args);
                                    Toast.makeText(getContext(), "Ouverture du cours " + clickedCourse.getName(), Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                Log.e("CourseListFragment", "Erreur lors de la navigation", e);
                                Toast.makeText(getContext(), "Erreur lors de la navigation", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }

                // Bouton de suppression
                if (btnDelete != null) {
                    btnDelete.setOnClickListener(v -> {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            Course courseToDelete = courses.get(position);
                            deleteCourse(courseToDelete);
                        }
                    });
                }
            }
        }
    }
}
