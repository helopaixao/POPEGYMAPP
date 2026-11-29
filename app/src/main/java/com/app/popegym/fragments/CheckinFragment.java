package com.app.popegym.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.app.popegym.R;
import com.app.popegym.network.ApiService;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CheckinFragment extends Fragment {

    private TextView txtResultadoCheckin;
    private ApiService apiService;
    private int alunoId = 1; // ID do aluno logado

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_checkin, container, false);

        Button btnMatriz = view.findViewById(R.id.btnCheckinMatriz);
        Button btnFilial = view.findViewById(R.id.btnCheckinFilial);
        txtResultadoCheckin = view.findViewById(R.id.txtResultadoCheckin);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        btnMatriz.setOnClickListener(v -> realizarCheckin("Matriz"));
        btnFilial.setOnClickListener(v -> realizarCheckin("Filial Centro"));

        return view;
    }

    private void realizarCheckin(String unidade) {
        JsonObject json = new JsonObject();
        json.addProperty("alunoId", alunoId);
        json.addProperty("unidade", unidade);

        apiService.fazerCheckin(json).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject res = response.body();
                    String mensagem = res.get("mensagem").getAsString();
                    int catraca = res.get("codigoCatraca").getAsInt();
                    String horario = res.get("horario").getAsString();

                    txtResultadoCheckin.setText(mensagem + "\n\n🔑 Código da Catraca: " + catraca + "\n⏰ Horário: " + horario);
// Correção na linha do Toast em CheckinFragment.java
                    Toast.makeText(getContext(), "Check-in efetuado com sucesso!", Toast.LENGTH_SHORT).show();                    // Toast.makeText corrigido:
                    Toast.makeText(getContext(), "Check-in efetuado com sucesso!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Erro de conexão ao fazer check-in.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}