package com.mestdag.gestionpointsetudiants;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.mestdag.gestionpointsetudiants.database.AppDatabase;
import android.util.Log;

public class MainActivity extends AppCompatActivity {
    private AppDatabase database;
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            database = AppDatabase.getInstance(this);
            Log.d(TAG, "Base de données initialisée avec succès");
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de l'initialisation de la base de données", e);
        }

        try {
            AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(R.id.nav_class_list).build();
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
            Log.d(TAG, "Navigation initialisée avec succès");
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de l'initialisation de la navigation", e);
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}