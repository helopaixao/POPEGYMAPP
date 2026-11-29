package com.app.popegym.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.app.popegym.R;
import com.app.popegym.models.TreinoResponse;
import java.util.List;

public class TreinoAdapter extends RecyclerView.Adapter<TreinoAdapter.TreinoViewHolder> {
    private List<TreinoResponse.TreinoItem> listaTreinos;

    public TreinoAdapter(List<TreinoResponse.TreinoItem> listaTreinos) {
        this.listaTreinos = listaTreinos;
    }

    @NonNull
    @Override
    public TreinoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_treino, parent, false);
        return new TreinoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TreinoViewHolder holder, int position) {
        TreinoResponse.TreinoItem treino = listaTreinos.get(position);
        holder.txtNomeFicha.setText(treino.getNomeFicha());
        holder.txtObjetivo.setText("Objetivo: " + treino.getObjetivo());
        holder.txtExercicio.setText("Exercício: " + treino.getNomeExercicio());
        holder.txtDetalhesExercicio.setText("Séries: " + treino.getSeries() + " | Reps: " + treino.getRepeticoes() + " | Carga: " + treino.getCargaKg() + "kg");

        if (treino.getObservacoes() != null && !treino.getObservacoes().isEmpty()) {
            holder.txtObservacoes.setText("Obs: " + treino.getObservacoes());
            holder.txtObservacoes.setVisibility(View.VISIBLE);
        } else {
            holder.txtObservacoes.setVisibility(View.GONE);
        }

        holder.cbConcluido.setOnCheckedChangeListener(null);
        holder.cbConcluido.setChecked(false);
        holder.cbConcluido.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                holder.txtExercicio.setPaintFlags(holder.txtExercicio.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                holder.txtExercicio.setAlpha(0.5f);
            } else {
                holder.txtExercicio.setPaintFlags(holder.txtExercicio.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                holder.txtExercicio.setAlpha(1.0f);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaTreinos != null ? listaTreinos.size() : 0;
    }

    public static class TreinoViewHolder extends RecyclerView.ViewHolder {
        TextView txtNomeFicha, txtObjetivo, txtExercicio, txtDetalhesExercicio, txtObservacoes;
        CheckBox cbConcluido;

        public TreinoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNomeFicha = itemView.findViewById(R.id.txtNomeFicha);
            txtObjetivo = itemView.findViewById(R.id.txtObjetivo);
            txtExercicio = itemView.findViewById(R.id.txtExercicio);
            txtDetalhesExercicio = itemView.findViewById(R.id.txtDetalhesExercicio);
            txtObservacoes = itemView.findViewById(R.id.txtObservacoes);
            cbConcluido = itemView.findViewById(R.id.cbConcluido);
        }
    }
}