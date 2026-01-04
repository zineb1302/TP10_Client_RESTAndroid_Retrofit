package ma.projet.restclient;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ma.projet.restclient.entities.Compte;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {
    private List<Compte> comptes;
    private OnEditClickListener onEditClickListener;
    private OnDeleteClickListener onDeleteClickListener;

    public interface OnEditClickListener {
        void onEditClick(Compte compte);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Compte compte);
    }

    public CompteAdapter(List<Compte> comptes, OnEditClickListener onEditClickListener, OnDeleteClickListener onDeleteClickListener) {
        this.comptes = comptes;
        this.onEditClickListener = onEditClickListener;
        this.onDeleteClickListener = onDeleteClickListener;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_compte, parent, false);
        return new CompteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        Compte compte = comptes.get(position);
        holder.bind(compte);
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    class CompteViewHolder extends RecyclerView.ViewHolder {
        private TextView textId;
        private TextView textSolde;
        private TextView textType;
        private TextView textDate;
        private Button btnEdit;
        private Button btnDelete;

        public CompteViewHolder(@NonNull View itemView) {
            super(itemView);
            textId = itemView.findViewById(R.id.textId);
            textSolde = itemView.findViewById(R.id.textSolde);
            textType = itemView.findViewById(R.id.textType);
            textDate = itemView.findViewById(R.id.textDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Compte compte) {
            textId.setText("ID: " + compte.getId());
            textSolde.setText("Solde: " + compte.getSolde());
            textType.setText("Type: " + compte.getType());
            if (compte.getDateCreation() != null) {
                textDate.setText("Date: " + compte.getDateCreation());
            } else {
                textDate.setText("Date: -");
            }

            btnEdit.setOnClickListener(v -> {
                if (onEditClickListener != null) {
                    onEditClickListener.onEditClick(compte);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (onDeleteClickListener != null) {
                    onDeleteClickListener.onDeleteClick(compte);
                }
            });
        }
    }
}

