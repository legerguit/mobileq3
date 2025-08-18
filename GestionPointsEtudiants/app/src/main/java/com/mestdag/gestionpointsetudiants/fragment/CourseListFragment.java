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

        final EditText nameInput = new EditText(getContext());
        nameInput.setHint("Nom du cours (ex: Mathématiques, Français...)");
        layout.addView(nameInput);

        final EditText descInput = new EditText(getContext());
        descInput.setHint("Description (optionnel)");
        layout.addView(descInput);

        builder.setView(layout);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String name = nameInput.getText().toString().trim();
            String description = descInput.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Veuillez entrer un nom de cours", Toast.LENGTH_SHORT).show();
            } else {
                addCourse(name, description);
            }
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void addCourse(String name, String description) {
        new Thread(() -> {
            try {
                Course newCourse = new Course();
                newCourse.setName(name);
                newCourse.setDescription(description);
                newCourse.setClassId(classId);

                database.courseDao().insert(newCourse);

                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Cours '" + name + "' ajouté avec succès!", Toast.LENGTH_SHORT).show();
                    loadCourses();
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Erreur lors de l'ajout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void loadCourses() {
        if (classId == -1) return;

        new Thread(() -> {
            try {
                List<Course> courses = database.courseDao().getCoursesByClass(classId);
                getActivity().runOnUiThread(() -> {
                    courseList.clear();
                    courseList.addAll(courses);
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

    private void deleteCourse(Course course) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Supprimer le cours");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer le cours '" + course.getName() + "' ?");

        builder.setPositiveButton("Supprimer", (dialog, which) -> {
            new Thread(() -> {
                try {
                    database.courseDao().delete(course);

                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Cours supprimé!", Toast.LENGTH_SHORT).show();
                        loadCourses();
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

                            Navigation.findNavController(v).navigate(R.id.action_course_list_to_evaluation_list, args);

                            Toast.makeText(getContext(), "Ouverture du cours " + clickedCourse.getName(), Toast.LENGTH_SHORT).show();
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
