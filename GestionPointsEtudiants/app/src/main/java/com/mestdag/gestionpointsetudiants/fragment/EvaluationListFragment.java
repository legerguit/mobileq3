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
import com.mestdag.gestionpointsetudiants.model.Evaluation;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;

public class EvaluationListFragment extends Fragment {
    private long courseId;
    private String courseName;
    private AppDatabase database;
    private RecyclerView recyclerView;
    private EvaluationAdapter adapter;
    private List<Evaluation> evaluationList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_evaluation_list, container, false);

        database = AppDatabase.getInstance(getContext());
        evaluationList = new ArrayList<>();

        // Récupérer les arguments
        if (getArguments() != null) {
            courseId = getArguments().getLong("courseId", -1);
            courseName = getArguments().getString("courseName", "");

            TextView titleView = view.findViewById(R.id.tv_evaluation_title);
            if (titleView != null) {
                titleView.setText("Évaluations - " + courseName);
            }
            
        } else {
            Toast.makeText(getContext(), "Erreur: Informations du cours manquantes", Toast.LENGTH_SHORT).show();
        }

        // Configuration RecyclerView
        recyclerView = view.findViewById(R.id.recycler_evaluations);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new EvaluationAdapter(evaluationList);
            recyclerView.setAdapter(adapter);
        }

        // Bouton d'ajout
        Button btnAddEvaluation = view.findViewById(R.id.btn_add_evaluation);
        if (btnAddEvaluation != null) {
            btnAddEvaluation.setOnClickListener(v -> showAddEvaluationDialog(0)); // 0 = évaluation racine
        }

        loadEvaluations();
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

    private void showAddEvaluationDialog(long parentId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(parentId == 0 ? "Ajouter une Évaluation" : "Ajouter une Sous-Évaluation");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        layout.setBackgroundColor(getResources().getColor(R.color.light_gray_background));

        final EditText nameInput = new EditText(getContext());
        nameInput.setHint("Nom de l'évaluation (ex: Examen 1)");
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

        final EditText pointsInput = new EditText(getContext());
        pointsInput.setHint("Points maximum (ex: 20)");
        pointsInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        pointsInput.setTextColor(getResources().getColor(R.color.white));
        pointsInput.setHintTextColor(getResources().getColor(R.color.gray_medium));
        pointsInput.setBackground(getResources().getDrawable(R.drawable.card_background));
        pointsInput.setPadding(12, 12, 12, 12);
        pointsInput.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        pointsInput.setFocusable(true);
        pointsInput.setFocusableInTouchMode(true);
        pointsInput.setClickable(true);
        layout.addView(pointsInput);

        builder.setView(layout);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String name = nameInput.getText().toString().trim();
            String pointsStr = pointsInput.getText().toString().trim();

            if (name.isEmpty() || pointsStr.isEmpty()) {
                Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    double points = Double.parseDouble(pointsStr);
                    if (points <= 0) {
                        Toast.makeText(getContext(), "Les points doivent être positifs", Toast.LENGTH_SHORT).show();
                    } else {
                        addEvaluation(name, points, parentId);
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Format de points invalide", Toast.LENGTH_SHORT).show();
                }
            }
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

    private void addEvaluation(String name, double points, long parentId) {
        new Thread(() -> {
            try {
                Evaluation newEvaluation = new Evaluation();
                newEvaluation.setName(name);
                newEvaluation.setPointsMax(points);
                newEvaluation.setCourseId(courseId);
                newEvaluation.setParentId(parentId);

                database.evaluationDao().insert(newEvaluation);

                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Évaluation '" + name + "' ajoutée avec succès!", Toast.LENGTH_SHORT).show();
                    loadEvaluations();
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Erreur lors de l'ajout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void loadEvaluations() {
        if (courseId == -1) return;

        new Thread(() -> {
            try {
                // Charger toutes les évaluations du cours (racines et sous-évaluations)
                List<Evaluation> evaluations = database.evaluationDao().getEvaluationsByCourse(courseId);
                getActivity().runOnUiThread(() -> {
                    evaluationList.clear();
                    evaluationList.addAll(evaluations);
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

    // Adapter pour les évaluations
    private class EvaluationAdapter extends RecyclerView.Adapter<EvaluationAdapter.EvaluationViewHolder> {
        private List<Evaluation> evaluations;

        public EvaluationAdapter(List<Evaluation> evaluations) {
            this.evaluations = evaluations;
        }

        @Override
        public EvaluationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evaluation, parent, false);
            return new EvaluationViewHolder(view);
        }

        @Override
        public void onBindViewHolder(EvaluationViewHolder holder, int position) {
            Evaluation evaluation = evaluations.get(position);
            holder.tvEvaluationName.setText(evaluation.getName());
            holder.tvEvaluationPoints.setText("/" + evaluation.getPointsMax() + " pts");
            
            // Indentation pour les sous-évaluations
            if (evaluation.getParentId() != 0) {
                holder.tvEvaluationName.setText("  ↳ " + evaluation.getName());
                // Utiliser une couleur plus visible pour les sous-évaluations
                holder.itemView.setBackgroundColor(getResources().getColor(R.color.card_background));
            } else {
                // Garder le fond par défaut pour les évaluations racines
                holder.itemView.setBackgroundColor(getResources().getColor(R.color.card_background));
            }
            
            // Améliorer la visibilité des points
            holder.tvEvaluationPoints.setTextColor(getResources().getColor(R.color.orange_accent));
        }

        @Override
        public int getItemCount() {
            return evaluations.size();
        }

        class EvaluationViewHolder extends RecyclerView.ViewHolder {
            TextView tvEvaluationName, tvEvaluationPoints;
            Button btnAddSub, btnSeeNotes;
            LinearLayout evaluationInfoLayout;

            EvaluationViewHolder(View itemView) {
                super(itemView);
                tvEvaluationName = itemView.findViewById(R.id.tv_evaluation_name);
                tvEvaluationPoints = itemView.findViewById(R.id.tv_evaluation_points);
                btnAddSub = itemView.findViewById(R.id.btn_add_sub_evaluation);
                btnSeeNotes = itemView.findViewById(R.id.btn_see_notes);
                evaluationInfoLayout = itemView.findViewById(R.id.evaluation_info_layout);

                // Bouton ajouter sous-évaluation
                if (btnAddSub != null) {
                    btnAddSub.setOnClickListener(v -> {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            Evaluation evaluation = evaluations.get(position);
                            // On ne peut ajouter des sous-évals qu'aux évaluations racines
                            if (evaluation.getParentId() == 0) {
                                showAddEvaluationDialog(evaluation.getId());
                            } else {
                                Toast.makeText(getContext(), "Impossible d'ajouter une sous-évaluation à une sous-évaluation", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }

                // Bouton voir les notes
                if (btnSeeNotes != null) {
                    btnSeeNotes.setOnClickListener(v -> {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            Evaluation evaluation = evaluations.get(position);

                            Bundle args = new Bundle();
                            args.putLong("evaluationId", evaluation.getId());
                            args.putString("evaluationName", evaluation.getName());
                            args.putDouble("evaluationMaxPoints", evaluation.getPointsMax());

                            Navigation.findNavController(v).navigate(R.id.action_evaluation_list_to_note_entry, args);

                            Toast.makeText(getContext(), "Notes pour " + evaluation.getName(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }
    }
}