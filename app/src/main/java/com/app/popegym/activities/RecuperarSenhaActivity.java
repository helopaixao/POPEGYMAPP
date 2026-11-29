package com.app.popegym.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.app.popegym.R;
import com.app.popegym.network.ApiService;
import com.google.gson.JsonObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RecuperarSenhaActivity extends AppCompatActivity {

    private EditText edtEmailRecuperacao, edtCodigo, edtNovaSenha;
    private Button btnAcao;
    private LinearLayout layoutPasso2;
    private ApiService apiService;

    private boolean codigoEnviado = false; // Controla se estamos no passo 1 ou passo 2

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recuperar_senha);

        edtEmailRecuperacao = findViewById(R.id.edtEmailRecuperacao);
        edtCodigo = findViewById(R.id.edtCodigo);
        edtNovaSenha = findViewById(R.id.edtNovaSenha);
        btnAcao = findViewById(R.id.btnEnviarRecuperacao);
        layoutPasso2 = findViewById(R.id.layoutPasso2); // Layout que esconde/mostra código e nova senha

        // Oculta os campos de código e nova senha inicialmente
        layoutPasso2.setVisibility(View.GONE);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        btnAcao.setOnClickListener(v -> {
            if (!codigoEnviado) {
                enviarCodigo();
            } else {
                validarEAlterarSenha();
            }
        });
    }

    private void enviarCodigo() {
        String email = edtEmailRecuperacao.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Digite o seu e-mail!", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObject json = new JsonObject();
        json.addProperty("email", email);

        apiService.enviarCodigoRecuperacao(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RecuperarSenhaActivity.this, "Código enviado para o e-mail!", Toast.LENGTH_LONG).show();
                    codigoEnviado = true;
                    edtEmailRecuperacao.setEnabled(false); // Trava o e-mail
                    layoutPasso2.setVisibility(View.VISIBLE); // Mostra os campos de código e nova senha
                    btnAcao.setText("CONFIRMAR E ALTERAR SENHA");
                } else {
                    Toast.makeText(RecuperarSenhaActivity.this, "E-mail não cadastrado.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(RecuperarSenhaActivity.this, "Erro de conexão.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void validarEAlterarSenha() {
        String email = edtEmailRecuperacao.getText().toString().trim();
        String codigo = edtCodigo.getText().toString().trim();
        String novaSenha = edtNovaSenha.getText().toString().trim();

        if (codigo.isEmpty() || novaSenha.isEmpty()) {
            Toast.makeText(this, "Preencha o código e a nova senha!", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("codigo", codigo);
        json.addProperty("novaSenha", novaSenha);

        apiService.validarEAlterarSenha(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RecuperarSenhaActivity.this, "Senha alterada com sucesso!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(RecuperarSenhaActivity.this, "Código inválido ou expirado.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(RecuperarSenhaActivity.this, "Erro de conexão.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}