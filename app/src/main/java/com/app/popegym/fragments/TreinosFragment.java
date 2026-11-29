package com.app.popegym.fragments;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.popegym.R;
import com.app.popegym.adapters.TreinoAdapter;
import com.app.popegym.models.TreinoResponse;
import com.app.popegym.network.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TreinosFragment extends Fragment {

    private RecyclerView recyclerTreinos;
    private LinearLayout containerAulasInscritas;
    private TextView txtResumoPlanoTreino;
    private TreinoAdapter treinoAdapter;
    private ApiService apiService;
    private int alunoId = 1; // ID do aluno logado

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_treinos, container, false);

        recyclerTreinos = view.findViewById(R.id.recyclerTreinos);
        recyclerTreinos.setLayoutManager(new LinearLayoutManager(getContext()));
        containerAulasInscritas = view.findViewById(R.id.containerAulasInscritas);

        // Criação dinâmica do TextView para o resumo do plano no topo da tela de treinos
        txtResumoPlanoTreino = new TextView(getContext());
        txtResumoPlanoTreino.setTextColor(Color.parseColor("#FFD700"));
        txtResumoPlanoTreino.setTextSize(15f);
        txtResumoPlanoTreino.setTypeface(null, Typeface.BOLD);
        txtResumoPlanoTreino.setPadding(0, 0, 0, 16);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        carregarResumoPlano();
        carregarTreinos(alunoId);
        carregarAulasInscritasDoAluno(alunoId);

        return view;
    }

    private void carregarResumoPlano() {
        apiService.getPlanoDoAluno(alunoId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject dados = response.body();
                    if (dados.has("plano_nome") && !dados.get("plano_nome").isJsonNull()) {
                        String nome = dados.get("plano_nome").getAsString();
                        String vencimento = dados.has("data_vencimento") && !dados.get("data_vencimento").isJsonNull()
                                ? dados.get("data_vencimento").getAsString() : "Ativo";
                        txtResumoPlanoTreino.setText("💳 Plano Ativo: " + nome + " (Venc: " + vencimento + ")");
                    } else {
                        txtResumoPlanoTreino.setText("💳 Plano Ativo: Nenhum plano contratado ⚠️");
                    }
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {}
        });
    }

    private void carregarTreinos(int alunoId) {
        apiService.getTreinos(alunoId).enqueue(new Callback<TreinoResponse>() {
            @Override
            public void onResponse(Call<TreinoResponse> call, Response<TreinoResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    TreinoResponse treinoResponse = response.body();
                    if (treinoResponse.getTreinos() != null && !treinoResponse.getTreinos().isEmpty()) {
                        treinoAdapter = new TreinoAdapter(treinoResponse.getTreinos());
                        recyclerTreinos.setAdapter(treinoAdapter);
                    }
                }
            }

            @Override
            public void onFailure(Call<TreinoResponse> call, Throwable t) {}
        });
    }

    private void carregarAulasInscritasDoAluno(int alunoId) {
        apiService.getAulasInscritas(alunoId).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonArray minhasAulas = response.body();
                    if (containerAulasInscritas != null) {
                        containerAulasInscritas.removeAllViews();

                        // Adiciona o resumo do plano no topo da listagem de treinos/aulas
                        containerAulasInscritas.addView(txtResumoPlanoTreino);

                        if (minhasAulas.size() == 0) {
                            TextView tvVazio = new TextView(getContext());
                            tvVazio.setText("Nenhuma aula agendada no momento.");
                            tvVazio.setTextColor(Color.parseColor("#AAAAAA"));
                            containerAulasInscritas.addView(tvVazio);
                            return;
                        }

                        for (int i = 0; i < minhasAulas.size(); i++) {
                            JsonObject aula = minhasAulas.get(i).getAsJsonObject();
                            String nome = aula.get("nome").getAsString();
                            String instrutor = aula.get("instrutor").getAsString();
                            String horario = aula.get("horario").getAsString();

                            LinearLayout cardAula = new LinearLayout(getContext());
                            cardAula.setOrientation(LinearLayout.VERTICAL);
                            cardAula.setPadding(16, 16, 16, 16);
                            cardAula.setBackgroundColor(Color.parseColor("#0A367A"));

                            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );
                            params.setMargins(0, 0, 0, 12);
                            cardAula.setLayoutParams(params);

                            TextView tvNome = new TextView(getContext());
                            tvNome.setText("📌 " + nome);
                            tvNome.setTextColor(Color.parseColor("#FFD700"));
                            tvNome.setTextSize(16f);
                            tvNome.setTypeface(null, Typeface.BOLD);

                            TextView tvDetalhes = new TextView(getContext());
                            tvDetalhes.setText("Instrutor: " + instrutor + " | " + horario);
                            tvDetalhes.setTextColor(Color.parseColor("#FFFFFF"));
                            tvDetalhes.setTextSize(13f);

                            cardAula.addView(tvNome);
                            cardAula.addView(tvDetalhes);

                            cardAula.setOnClickListener(v -> {
                                new AlertDialog.Builder(getContext())
                                        .setTitle("Aula Agendada: " + nome)
                                        .setMessage("Instrutor(a): " + instrutor + "\nHorário: " + horario + "\n\nApresente-se na recepção 10 minutos antes.")
                                        .setPositiveButton("Fechar", null)
                                        .show();
                            });

                            containerAulasInscritas.addView(cardAula);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {}
        });
    }
}