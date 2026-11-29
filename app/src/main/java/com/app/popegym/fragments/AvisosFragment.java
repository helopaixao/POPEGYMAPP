package com.app.popegym.fragments;

import android.graphics.Color;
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

public class AvisosFragment extends Fragment {

    private LinearLayout containerAvisos;
    private ApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_avisos, container, false);
        containerAvisos = view.findViewById(R.id.containerAvisos);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        carregarAvisos();

        return view;
    }

    private void carregarAvisos() {
        apiService.getAvisos().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    JsonObject resp = response.body();
                    if (resp.has("avisos")) {
                        JsonArray lista = resp.getAsJsonArray("avisos");
                        containerAvisos.removeAllViews();

                        for (int i = 0; i < lista.size(); i++) {
                            JsonObject aviso = lista.get(i).getAsJsonObject();
                            String titulo = aviso.get("titulo").getAsString();
                            String mensagem = aviso.get("mensagem").getAsString();
                            String data = aviso.get("data").getAsString();

                            TextView tv = new TextView(getContext());
                            tv.setText("📌 " + titulo + "\n\n" + mensagem + "\n\n🗓 " + data);
                            tv.setTextColor(Color.parseColor("#FFFFFF"));
                            tv.setTextSize(16); // Corrigido para definir o tamanho da fonte corretamente
                            tv.setPadding(16, 16, 16, 16);

                            containerAvisos.addView(tv);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {}
        });
    }
}