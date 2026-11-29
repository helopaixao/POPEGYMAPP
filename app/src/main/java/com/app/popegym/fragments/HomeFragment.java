package com.app.popegym.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.app.popegym.R;
import com.app.popegym.network.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    private TextView txtBoasVindas, txtAvisos;
    private Button btnCheckin, btnMeusTreinos, btnMeuPlano, btnAulasColetivas;
    private ApiService apiService;
    private int alunoId = 1;
    private String nomeAluno;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        if (requireActivity().getIntent() != null) {
            alunoId = requireActivity().getIntent().getIntExtra("ALUNO_ID", 1);
            nomeAluno = requireActivity().getIntent().getStringExtra("ALUNO_NOME");
        }

        txtBoasVindas = view.findViewById(R.id.txtBoasVindas);
        txtAvisos = view.findViewById(R.id.txtAvisos);
        btnCheckin = view.findViewById(R.id.btnCheckin);
        btnMeusTreinos = view.findViewById(R.id.btnMeusTreinos);
        btnMeuPlano = view.findViewById(R.id.btnMeuPlano);
        btnAulasColetivas = view.findViewById(R.id.btnAulasColetivas);

        if (nomeAluno != null && !nomeAluno.isEmpty()) {
            txtBoasVindas.setText("Olá, " + nomeAluno + "! 💪");
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        carregarAvisos();
        verificarNotificacaoVencimento(); // <--- Alerta automático de vencimento integrado

        btnCheckin.setOnClickListener(v -> realizarCheckinDigital());

        btnMeuPlano.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), PlanoFragment.class);
            intent.putExtra("ALUNO_ID", alunoId);
            startActivity(intent);
        });

        btnMeusTreinos.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_treinos);
        });

        btnAulasColetivas.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_aulas);
        });

        return view;
    }

    private void realizarCheckinDigital() {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);
        json.addProperty("unidade", "Unidade Central");

        apiService.fazerCheckin(json).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject obj = response.body();
                    String msg = obj.get("mensagem").getAsString();
                    int codigo = obj.get("codigoCatraca").getAsInt();

                    new AlertDialog.Builder(requireContext())
                            .setTitle("Check-in Liberado! ✅")
                            .setMessage(msg + "\n\nToken de Acesso na Catraca: #" + codigo)
                            .setPositiveButton("OK", null)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Erro de rede no check-in.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void carregarAvisos() {
        apiService.getAvisos().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject json = response.body();
                    if (json.has("avisos")) {
                        JsonArray lista = json.getAsJsonArray("avisos");
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < lista.size(); i++) {
                            JsonObject item = lista.get(i).getAsJsonObject();
                            sb.append("• ").append(item.get("titulo").getAsString())
                                    .append(" (").append(item.get("data").getAsString()).append(")\n")
                                    .append(item.get("mensagem").getAsString()).append("\n\n");
                        }
                        if (txtAvisos != null) {
                            txtAvisos.setText(sb.toString().trim());
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (txtAvisos != null && isAdded()) {
                    txtAvisos.setText("Não foi possível carregar os avisos.");
                }
            }
        });
    }

    private void verificarNotificacaoVencimento() {
        apiService.getPlanoDoAluno(alunoId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject obj = response.body();
                    if (obj.has("data_vencimento") && !obj.get("data_vencimento").isJsonNull()) {
                        String dataVencimentoStr = obj.get("data_vencimento").getAsString();

                        new AlertDialog.Builder(requireContext())
                                .setTitle("⚠️ Alerta de Vencimento")
                                .setMessage("O seu plano atual vence em: " + dataVencimentoStr + ".\n\nRenove antecipadamente para evitar a suspensão do check-in automático.")
                                .setPositiveButton("Ver Plano", (dialog, which) -> {
                                    Intent intent = new Intent(getContext(), PlanoFragment.class);
                                    intent.putExtra("ALUNO_ID", alunoId);
                                    startActivity(intent);
                                })
                                .setNegativeButton("Fechar", null)
                                .show();
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                // Falhas silenciosas de rede não interrompem a experiência principal
            }
        });
    }
}