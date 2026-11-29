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
import androidx.fragment.app.Fragment;

import com.app.popegym.R;
import com.app.popegym.network.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EvolucaoFragment extends Fragment {

    private LinearLayout containerEvolucao;
    private ApiService apiService;
    private int alunoId = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_evolucao, container, false);

        containerEvolucao = view.findViewById(R.id.containerEvolucao);

        if (requireActivity().getIntent() != null) {
            alunoId = requireActivity().getIntent().getIntExtra("ALUNO_ID", 1);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        carregarHistoricoEvolucao();

        return view;
    }

    private void carregarHistoricoEvolucao() {
        apiService.getHistoricoEvolucao(alunoId).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonArray historico = response.body();
                    containerEvolucao.removeAllViews();

                    if (historico.size() == 0) {
                        TextView tvVazio = new TextView(getContext());
                        tvVazio.setText("Nenhum registo de evolução encontrado.");
                        tvVazio.setTextColor(Color.parseColor("#AAAAAA"));
                        containerEvolucao.addView(tvVazio);
                        return;
                    }

                    for (int i = 0; i < historico.size(); i++) {
                        JsonObject registro = historico.get(i).getAsJsonObject();
                        String data = registro.has("data") ? registro.get("data").getAsString() : "Data não informada";
                        String peso = registro.has("peso") ? registro.get("peso").getAsString() : "-";
                        String gordura = registro.has("percentualGordura") ? registro.get("percentualGordura").getAsString() : "-";

                        LinearLayout card = new LinearLayout(getContext());
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(16, 16, 16, 16);
                        card.setBackgroundColor(Color.parseColor("#0A367A"));

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );
                        params.setMargins(0, 0, 0, 12);
                        card.setLayoutParams(params);

                        TextView tvData = new TextView(getContext());
                        tvData.setText("📅 Avaliação: " + data);
                        tvData.setTextColor(Color.parseColor("#FFD700"));
                        tvData.setTextSize(16f);
                        tvData.setTypeface(null, Typeface.BOLD);

                        TextView tvDetalhes = new TextView(getContext());
                        tvDetalhes.setText("⚖️ Peso: " + peso + " kg\n🔥 % de Gordura: " + gordura + "%");
                        tvDetalhes.setTextColor(Color.parseColor("#FFFFFF"));
                        tvDetalhes.setTextSize(14f);
                        tvDetalhes.setPadding(0, 8, 0, 0);

                        card.addView(tvData);
                        card.addView(tvDetalhes);

                        containerEvolucao.addView(card);
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                if (isAdded()) {
                    TextView tvErro = new TextView(getContext());
                    tvErro.setText("Erro ao carregar o histórico de evolução.");
                    tvErro.setTextColor(Color.parseColor("#FF6B6B"));
                    containerEvolucao.addView(tvErro);
                }
            }
        });
    }
}