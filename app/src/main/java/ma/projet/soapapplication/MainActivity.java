package ma.projet.soapapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ma.projet.soapapplication.adapter.CompteAdapter;
import ma.projet.soapapplication.beans.TypeCompte;
import ma.projet.soapapplication.beans.Compte;
import ma.projet.soapapplication.ws.Service;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button btnAdd;
    private final CompteAdapter adapter = new CompteAdapter();
    private final Service service = new Service();

    // Executor pour exécuter le code en arrière-plan
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadComptes();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Listener pour la suppression
        adapter.setOnDeleteClick(compte -> {
            new MaterialAlertDialogBuilder(MainActivity.this)
                    .setTitle("Supprimer le compte")
                    .setMessage("Voulez-vous vraiment supprimer ce compte ?")
                    .setPositiveButton("Supprimer", (dialog, which) -> deleteCompte(compte))
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        // Listener pour la modification
        adapter.setOnEditClick(compte -> showEditCompteDialog(compte));
    }

    private void setupListeners() {
        btnAdd.setOnClickListener(v -> showAddCompteDialog());
    }

    private void showAddCompteDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.popup, null);

        TextInputEditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioButton radioCourant = dialogView.findViewById(R.id.radioCourant);
        RadioButton radioEpargne = dialogView.findViewById(R.id.radioEpargne);

        // Sélectionner COURANT par défaut
        radioCourant.setChecked(true);

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setTitle("Nouveau compte")
                .setPositiveButton("Ajouter", (dialog, which) -> {
                    String soldeStr = etSolde.getText() != null ? etSolde.getText().toString().trim() : "";

                    // Validation du solde
                    if (soldeStr.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Veuillez entrer un solde", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double solde;
                    try {
                        solde = Double.parseDouble(soldeStr);
                        if (solde < 0) {
                            Toast.makeText(MainActivity.this, "Le solde ne peut pas être négatif", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(MainActivity.this, "Solde invalide", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    TypeCompte type = radioCourant.isChecked() ? TypeCompte.COURANT : TypeCompte.EPARGNE;

                    createCompte(solde, type);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showEditCompteDialog(Compte compte) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.popup, null);

        TextInputEditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioButton radioCourant = dialogView.findViewById(R.id.radioCourant);
        RadioButton radioEpargne = dialogView.findViewById(R.id.radioEpargne);

        // Pré-remplir avec les valeurs actuelles
        etSolde.setText(String.valueOf(compte.getSolde()));
        if (compte.getType() == TypeCompte.COURANT) {
            radioCourant.setChecked(true);
        } else {
            radioEpargne.setChecked(true);
        }

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setTitle("Modifier le compte #" + compte.getId())
                .setPositiveButton("Modifier", (dialog, which) -> {
                    String soldeStr = etSolde.getText() != null ? etSolde.getText().toString().trim() : "";

                    if (soldeStr.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Veuillez entrer un solde", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double solde;
                    try {
                        solde = Double.parseDouble(soldeStr);
                        if (solde < 0) {
                            Toast.makeText(MainActivity.this, "Le solde ne peut pas être négatif", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(MainActivity.this, "Solde invalide", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    TypeCompte type = radioCourant.isChecked() ? TypeCompte.COURANT : TypeCompte.EPARGNE;

                    // Mettre à jour le compte
                    compte.setSolde(solde);
                    compte.setType(type);

                    // TODO: Appeler le service pour mettre à jour sur le serveur
                    // Pour l'instant, on met juste à jour localement
                    adapter.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "Compte modifié (local)", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void createCompte(double solde, TypeCompte type) {
        executor.execute(() -> {
            try {
                boolean success = service.createCompte(solde, type);
                runOnUiThread(() -> {
                    if (success) {
                        Toast.makeText(MainActivity.this, "Compte créé avec succès", Toast.LENGTH_SHORT).show();
                        loadComptes();
                    } else {
                        Toast.makeText(MainActivity.this, "Erreur lors de la création", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void deleteCompte(Compte compte) {
        executor.execute(() -> {
            try {
                boolean success = service.deleteCompte(compte.getId());
                runOnUiThread(() -> {
                    if (success) {
                        adapter.removeCompte(compte);
                        Toast.makeText(MainActivity.this, "Compte supprimé", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void loadComptes() {
        executor.execute(() -> {
            try {
                List<Compte> comptes = service.getComptes();
                runOnUiThread(() -> {
                    if (comptes != null && !comptes.isEmpty()) {
                        adapter.updateComptes(comptes);
                        Toast.makeText(MainActivity.this, comptes.size() + " compte(s) chargé(s)", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Aucun compte trouvé", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Erreur de chargement: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Arrêter l'executor proprement
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}