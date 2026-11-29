package com.app.popegym.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.app.popegym.R;
import com.app.popegym.network.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AulasFragment extends Fragment {
    private LinearLayout containerAulas;
    private ApiService apiService;
    private int alunoId = 1; // ID do aluno logado

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_aulas, container, false);
        containerAulas = view.findViewById(R.id.containerAulas);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        carregarDadosEExibir();
        return view;
    }

    private void carregarDadosEExibir() {
        // Primeiro buscamos as aulas inscritas do aluno, depois todas as aulas gerais
        apiService.getAulasInscritas(alunoId).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> responseInscritas) {
                JsonArray minhasAulas = (responseInscritas.isSuccessful() && responseInscritas.body() != null) ? responseInscritas.body() : new JsonArray();

                apiService.getAulas().enqueue(new Callback<JsonArray>() {
                    @Override
                    public void onResponse(Call<JsonArray> call, Response<JsonArray> responseGeral) {
                        if (isAdded() && responseGeral.isSuccessful() && responseGeral.body() != null) {
                            JsonArray todasAulas = responseGeral.body();
                            containerAulas.removeAllViews();

                            for (int i = 0; i < todasAulas.size(); i++) {
                                JsonObject aula = todasAulas.get(i).getAsJsonObject();
                                int aulaId = aula.get("id").getAsInt();
                                String nome = aula.get("nome").getAsString();
                                String instrutor = aula.get("instrutor").getAsString();
                                String horario = aula.get("horario").getAsString();

                                // Verifica se o aluno já está inscrito nesta aula
                                boolean jaInscrito = false;
                                for (int j = 0; j < minhasAulas.size(); j++) {
                                    if (minhasAulas.get(j).getAsJsonObject().get("id").getAsInt() == aulaId) {
                                        jaInscrito = true;
                                        break;
                                    }
                                }

                                View card = LayoutInflater.from(getContext()).inflate(R.layout.item_aula, containerAulas, false);
                                TextView txtNome = card.findViewById(R.id.txtNomeAula);
                                TextView txtDetalhes = card.findViewById(R.id.txtDetalhesAula);
                                Button btnAcao = card.findViewById(R.id.btnAcaoAula);

                                txtNome.setText(nome);
                                txtDetalhes.setText("Instrutor: " + instrutor + "\nHorário: " + horario);

                                // Configuração visual responsiva do botão único
                                final boolean inscritoFinal = jaInscrito;
                                if (inscritoFinal) {
                                    btnAcao.setText("Cancelar Inscrição");
                                    btnAcao.setBackgroundColor(getResources().getColor(android.R.color.holo_red_dark));
                                } else {
                                    btnAcao.setText("Inscrever-se");
                                    btnAcao.setBackgroundColor(getResources().getColor(android.R.color.holo_orange_light));
                                }

                                // Ação do botão (Alterna entre Inscrever e Cancelar)
                                btnAcao.setOnClickListener(v -> {
                                    if (inscritoFinal) {
                                        cancelarInscricao(aulaId);
                                    } else {
                                        realizarInscricao(aulaId);
                                    }
                                });

                                // Clicar no card abre detalhes específicos da aula
                                card.setOnClickListener(v -> {
                                    new AlertDialog.Builder(getContext())
                                            .setTitle("Detalhes da Aula: " + nome)
                                            .setMessage("Instrutor(a): " + instrutor + "\nHorário: " + horario + "\nStatus: " + (inscritoFinal ? "Inscrito(a) ✅" : "Não inscrito(a)"))
                                            .setPositiveButton("OK", null)
                                            .show();
                                });

                                containerAulas.addView(card);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonArray> call, Throwable t) {}
                });
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {}
        });
    }

    private void realizarInscricao(int aulaId) {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);
        json.addProperty("aulaId", aulaId);

        apiService.inscreverAula(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isAdded() && response.isSuccessful()) {
                    Toast.makeText(getContext(), "Inscrição efetuada com sucesso! 🚀", Toast.LENGTH_SHORT).show();
                    carregarDadosEExibir();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {}
        });
    }

    private void cancelarInscricao(int aulaId) {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);
        json.addProperty("aulaId", aulaId);

        apiService.cancelarAula(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isAdded() && response.isSuccessful()) {
                    Toast.makeText(getContext(), "Inscrição cancelada com sucesso.", Toast.LENGTH_SHORT).show();
                    carregarDadosEExibir();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {}
        });
    }
}