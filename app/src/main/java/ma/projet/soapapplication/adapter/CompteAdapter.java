package ma.projet.soapapplication.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ma.projet.soapapplication.R;
import ma.projet.soapapplication.beans.Compte;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {

    private final List<Compte> comptes = new ArrayList<>();

    // Listeners pour gérer les clics sur Modifier et Supprimer
    private OnItemClickListener onEditClick;
    private OnItemClickListener onDeleteClick;

    public interface OnItemClickListener {
        void onClick(Compte compte);
    }

    public void setOnEditClick(OnItemClickListener listener) {
        this.onEditClick = listener;
    }

    public void setOnDeleteClick(OnItemClickListener listener) {
        this.onDeleteClick = listener;
    }

    /**
     * Met à jour la liste des comptes affichés.
     */
    public void updateComptes(List<Compte> newComptes) {
        comptes.clear();
        comptes.addAll(newComptes);
        notifyDataSetChanged();
    }

    /**
     * Supprime un compte de la liste.
     */
    public void removeCompte(Compte compte) {
        int position = comptes.indexOf(compte);
        if (position >= 0) {
            comptes.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item, parent, false);
        return new CompteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        holder.bind(comptes.get(position));
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    /**
     * Classe ViewHolder pour gérer les vues individuelles.
     */
    public class CompteViewHolder extends RecyclerView.ViewHolder {
        private final TextView id;
        private final TextView solde;
        private final Chip type;
        private final TextView crDate;
        private final MaterialButton btnEdit;
        private final MaterialButton btnDelete;

        public CompteViewHolder(@NonNull View view) {
            super(view);
            id = view.findViewById(R.id.textId);
            solde = view.findViewById(R.id.textSolde);
            type = view.findViewById(R.id.textType);
            crDate = view.findViewById(R.id.textDate);
            btnEdit = view.findViewById(R.id.btnEdit);
            btnDelete = view.findViewById(R.id.btnDelete);
        }

        /**
         * Associe un objet Compte aux vues.
         */
        public void bind(final Compte compte) {
            id.setText("Compte Numéro " + compte.getId());
            solde.setText(compte.getSolde() + " DH");
            type.setText(compte.getType().name());

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            crDate.setText(sdf.format(compte.getDateCreation()));

            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (onEditClick != null) {
                        onEditClick.onClick(compte);
                    }
                }
            });

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (onDeleteClick != null) {
                        onDeleteClick.onClick(compte);
                    }
                }
            });
        }
    }
}
