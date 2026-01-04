package ma.projet.restclient;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CompteAdapter adapter;
    private FloatingActionButton fabAdd;
    private RadioButton radioJson, radioXml;
    private CompteRepository repository;
    private String currentFormat = "JSON";
    private List<Compte> comptesList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialiser les vues
        recyclerView = findViewById(R.id.recyclerViewComptes);
        fabAdd = findViewById(R.id.fabAdd);
        radioJson = findViewById(R.id.radioJson);
        radioXml = findViewById(R.id.radioXml);

        // Configurer RecyclerView
        adapter = new CompteAdapter(comptesList, this::onEditClick, this::onDeleteClick);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Initialiser le repository avec JSON par défaut
        repository = new CompteRepository(currentFormat);

        // Charger les comptes au démarrage
        loadComptes();

        // Gérer le changement de format
        radioJson.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                currentFormat = "JSON";
                repository = new CompteRepository(currentFormat);
                loadComptes();
            }
        });

        radioXml.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                currentFormat = "XML";
                repository = new CompteRepository(currentFormat);
                loadComptes();
            }
        });

        // Bouton pour ajouter un compte
        fabAdd.setOnClickListener(v -> showAddCompteDialog());
    }

    private void loadComptes() {
        repository.getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    comptesList.clear();
                    comptesList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Erreur lors du chargement", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddCompteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.ajouter_compte));

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_compte, null);
        builder.setView(dialogView);

        EditText editSolde = dialogView.findViewById(R.id.editSolde);
        RadioGroup radioGroupType = dialogView.findViewById(R.id.radioGroupType);
        RadioButton radioCourant = dialogView.findViewById(R.id.radioCourant);
        RadioButton radioEpargne = dialogView.findViewById(R.id.radioEpargne);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String soldeStr = editSolde.getText().toString();
            if (soldeStr.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer un solde", Toast.LENGTH_SHORT).show();
                return;
            }

            double solde = Double.parseDouble(soldeStr);
            String type = radioCourant.isChecked() ? "COURANT" : "EPARGNE";

            Compte compte = new Compte();
            compte.setSolde(solde);
            compte.setType(type);

            repository.addCompte(compte, new Callback<Compte>() {
                @Override
                public void onResponse(Call<Compte> call, Response<Compte> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Compte ajouté avec succès", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadComptes();
                    } else {
                        Toast.makeText(MainActivity.this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Compte> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void onEditClick(Compte compte) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.modifier_compte));

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_compte, null);
        builder.setView(dialogView);

        EditText editSolde = dialogView.findViewById(R.id.editSolde);
        RadioGroup radioGroupType = dialogView.findViewById(R.id.radioGroupType);
        RadioButton radioCourant = dialogView.findViewById(R.id.radioCourant);
        RadioButton radioEpargne = dialogView.findViewById(R.id.radioEpargne);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        // Pré-remplir les champs
        editSolde.setText(String.valueOf(compte.getSolde()));
        if ("COURANT".equals(compte.getType())) {
            radioCourant.setChecked(true);
        } else {
            radioEpargne.setChecked(true);
        }

        // Changer le texte du bouton
        btnSave.setText(getString(R.string.modifier));

        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String soldeStr = editSolde.getText().toString();
            if (soldeStr.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer un solde", Toast.LENGTH_SHORT).show();
                return;
            }

            double solde = Double.parseDouble(soldeStr);
            String type = radioCourant.isChecked() ? "COURANT" : "EPARGNE";

            compte.setSolde(solde);
            compte.setType(type);

            repository.updateCompte(compte.getId(), compte, new Callback<Compte>() {
                @Override
                public void onResponse(Call<Compte> call, Response<Compte> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Compte modifié avec succès", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadComptes();
                    } else {
                        Toast.makeText(MainActivity.this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Compte> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void onDeleteClick(Compte compte) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le compte")
                .setMessage("Êtes-vous sûr de vouloir supprimer ce compte?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    repository.deleteCompte(compte.getId(), new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(MainActivity.this, "Compte supprimé avec succès", Toast.LENGTH_SHORT).show();
                                loadComptes();
                            } else {
                                Toast.makeText(MainActivity.this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(MainActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Non", null)
                .show();
    }
}

