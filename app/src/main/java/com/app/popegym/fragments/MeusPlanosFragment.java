package com.app.popegym.fragments;

import android.app.AlertDialog;
import android.graphics.Color;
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

public class MeusPlanosFragment extends Fragment {

    private TextView txtNomePlano, txtDescricaoPlano, txtValor, txtStatus, txtVencimento;
    private Button btnCancelarPlano;
    private LinearLayout containerPlanosDisponiveis, containerPagamentos;
    private ApiService apiService;
    private int alunoId = 1; // ID do aluno logado

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meus_planos, container, false);

        txtNomePlano = view.findViewById(R.id.txtNomePlano);
        txtDescricaoPlano = view.findViewById(R.id.txtDescricaoPlano);
        txtValor = view.findViewById(R.id.txtValor);
        txtStatus = view.findViewById(R.id.txtStatus);
        txtVencimento = view.findViewById(R.id.txtVencimento);
        btnCancelarPlano = view.findViewById(R.id.btnCancelarPlano);
        containerPlanosDisponiveis = view.findViewById(R.id.containerPlanosDisponiveis);
        containerPagamentos = view.findViewById(R.id.containerPagamentos);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        btnCancelarPlano.setOnClickListener(v -> cancelarAssinaturaPlano());

        carregarPlanoDoAluno();
        carregarPlanosDisponiveis();
        carregarHistoricoPagamentos();

        return view;
    }

    private void carregarPlanoDoAluno() {
        apiService.getPlanoDoAluno(alunoId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject dados = response.body();

                    if (dados.has("plano_nome") && !dados.get("plano_nome").isJsonNull()) {
                        String nome = dados.get("plano_nome").getAsString();
                        String desc = dados.has("descricao") && !dados.get("descricao").isJsonNull() ? dados.get("descricao").getAsString() : "Sem descrição";
                        double valor = dados.get("valor").getAsDouble();
                        String vencimento = dados.has("data_vencimento") && !dados.get("data_vencimento").isJsonNull()
                                ? dados.get("data_vencimento").getAsString() : "Indefinido";

                        txtNomePlano.setText("Plano: " + nome);
                        txtDescricaoPlano.setText(desc);
                        txtValor.setText(String.format("Valor: R$ %.2f / mês", valor));
                        txtStatus.setText("Status: Ativo ✅");
                        txtStatus.setTextColor(Color.parseColor("#2E7D32"));
                        txtVencimento.setText("Vencimento: " + vencimento);

                        btnCancelarPlano.setVisibility(View.VISIBLE);
                    } else {
                        txtNomePlano.setText("Nenhum plano contratado");
                        txtDescricaoPlano.setText("Assine um plano abaixo para liberar todos os recursos.");
                        txtValor.setText("Valor: R$ 0.00");
                        txtStatus.setText("Status: Inativo ⚠️");
                        txtStatus.setTextColor(Color.parseColor("#D32F2F"));
                        txtVencimento.setText("Vencimento: --/--/----");

                        btnCancelarPlano.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (isAdded()) {
                    txtNomePlano.setText("Erro ao carregar plano");
                }
            }
        });
    }

    private void carregarPlanosDisponiveis() {
        apiService.getPlanosDisponiveis().enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonArray planos = response.body();
                    if (containerPlanosDisponiveis != null) {
                        containerPlanosDisponiveis.removeAllViews();

                        for (int i = 0; i < planos.size(); i++) {
                            JsonObject plano = planos.get(i).getAsJsonObject();
                            int planoId = plano.get("id").getAsInt();
                            String nome = plano.get("nome").getAsString();
                            double valor = plano.get("valor").getAsDouble();

                            View card = LayoutInflater.from(getContext()).inflate(R.layout.item_plano, containerPlanosDisponiveis, false);
                            TextView txtNomeItem = card.findViewById(R.id.txtNomePlanoItem);
                            TextView txtValorItem = card.findViewById(R.id.txtValorPlanoItem);
                            Button btnAssinar = card.findViewById(R.id.btnAssinarPlano);

                            txtNomeItem.setText(nome);
                            txtValorItem.setText(String.format("R$ %.2f / mês", valor));

                            btnAssinar.setOnClickListener(v -> assinarPlano(planoId));

                            containerPlanosDisponiveis.addView(card);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {}
        });
    }

    private void carregarHistoricoPagamentos() {
        if (containerPagamentos == null) return;

        apiService.getHistoricoPagamentos(alunoId).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonArray lista = response.body();
                    containerPagamentos.removeAllViews();

                    for (int i = 0; i < lista.size(); i++) {
                        JsonObject pag = lista.get(i).getAsJsonObject();
                        String data = pag.has("data_pagamento") && !pag.get("data_pagamento").isJsonNull() ? pag.get("data_pagamento").getAsString() : "Recente";
                        double valor = pag.has("valor") && !pag.get("valor").isJsonNull() ? pag.get("valor").getAsDouble() : 0.0;
                        String status = pag.has("status") && !pag.get("status").isJsonNull() ? pag.get("status").getAsString() : "Pago";

                        TextView tv = new TextView(getContext());
                        tv.setText("📄 Fatura " + data + " - R$ " + String.format("%.2f", valor) + " (" + status + ")");
                        tv.setTextColor(Color.parseColor("#FFFFFF"));
                        tv.setPadding(0, 8, 0, 8);
                        containerPagamentos.addView(tv);
                    }
                }
            }
            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {}
        });
    }

    private void assinarPlano(int planoId) {
        String[] metodos = {"Cartão de Crédito 💳", "PIX Real (Copia e Cola) 💠"};

        new AlertDialog.Builder(getContext())
                .setTitle("Gateway de Pagamento 🔒")
                .setItems(metodos, (dialog, which) -> {
                    if (which == 0) {
                        processarPagamentoNoGateway(planoId, "Cartão de Crédito");
                    } else {
                        iniciarPagamentoPix(planoId);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void iniciarPagamentoPix(int planoId) {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);
        json.addProperty("planoId", planoId);

        Toast.makeText(getContext(), "Gerando QR Code PIX...", Toast.LENGTH_SHORT).show();

        apiService.gerarPix(json).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject resPix = response.body();
                    String copiaECola = resPix.get("copiaECola").getAsString();
                    double valor = resPix.get("valor").getAsDouble();

                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle("Pagamento via PIX 💠");

                    final android.widget.EditText input = new android.widget.EditText(getContext());
                    input.setText(copiaECola);
                    input.setFocusable(false);
                    input.setTextIsSelectable(true);

                    LinearLayout layout = new LinearLayout(getContext());
                    layout.setOrientation(LinearLayout.VERTICAL);
                    layout.setPadding(32, 16, 32, 16);

                    TextView info = new TextView(getContext());
                    info.setText("Valor: R$ " + String.format("%.2f", valor) + "\n\nCopie o código PIX abaixo e cole no aplicativo do seu banco:");
                    info.setTextColor(Color.parseColor("#001F54"));

                    layout.addView(info);
                    layout.addView(input);
                    builder.setView(layout);

                    builder.setPositiveButton("Copiar Código PIX", (d, w) -> {
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        android.content.ClipData clip = android.content.ClipData.newPlainText("PIX Copia e Cola", copiaECola);
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(getContext(), "Código PIX copiado para a área de transferência! 📋", Toast.LENGTH_LONG).show();
                    });

                    builder.setNeutralButton("Já fiz o pagamento ✅", (d, w) -> {
                        processarPagamentoNoGateway(planoId, "PIX");
                    });

                    builder.setNegativeButton("Cancelar", null);
                    builder.show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(getContext(), "Erro ao conectar com o serviço PIX.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void processarPagamentoNoGateway(int planoId, String metodo) {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);
        json.addProperty("planoId", planoId);
        json.addProperty("metodoPagamento", metodo);

        Toast.makeText(getContext(), "Processando pagamento via " + metodo + "...", Toast.LENGTH_SHORT).show();

        apiService.processarPagamento(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isAdded() && response.isSuccessful()) {
                    Toast.makeText(getContext(), "Pagamento Aprovado! Plano ativado com sucesso! 🚀", Toast.LENGTH_LONG).show();
                    carregarPlanoDoAluno();
                    carregarHistoricoPagamentos();
                } else {
                    Toast.makeText(getContext(), "Erro ao processar o pagamento.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Erro de conexão com o gateway.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelarAssinaturaPlano() {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);

        apiService.cancelarPlano(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isAdded() && response.isSuccessful()) {
                    Toast.makeText(getContext(), "Assinatura cancelada com sucesso.", Toast.LENGTH_LONG).show();
                    carregarPlanoDoAluno();
                } else {
                    Toast.makeText(getContext(), "Erro ao cancelar plano.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Erro de conexão.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}