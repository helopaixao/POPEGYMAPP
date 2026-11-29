package com.app.popegym.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class CadastroActivity extends AppCompatActivity {
    private EditText edtNome, edtEmail, edtSenha, edtCodigo;
    private Button btnCadastrar, btnConfirmarCodigo;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        edtNome = findViewById(R.id.edtNome);
        edtEmail = findViewById(R.id.edtEmail);
        edtSenha = findViewById(R.id.edtSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);

        edtCodigo = findViewById(R.id.edtCodigo);
        btnConfirmarCodigo = findViewById(R.id.btnConfirmarCodigo);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        btnCadastrar.setOnClickListener(v -> solicitarCodigoCadastro());
        btnConfirmarCodigo.setOnClickListener(v -> confirmarCadastro());
    }

    private void solicitarCodigoCadastro() {
        String nome = edtNome.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String senha = edtSenha.getText().toString().trim();

        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        btnCadastrar.setEnabled(false);
        btnCadastrar.setText("Enviando...");

        JsonObject json = new JsonObject();
        json.addProperty("nome", nome);
        json.addProperty("email", email);
        json.addProperty("senha", senha);

        apiService.solicitarCadastro(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                btnCadastrar.setEnabled(true);
                btnCadastrar.setText("Reenviar Código");

                if (response.isSuccessful()) {
                    Toast.makeText(CadastroActivity.this, "Código enviado! Verifique seu Gmail.", Toast.LENGTH_LONG).show();

                    // Trava os campos iniciais e mostra a área do código
                    edtNome.setEnabled(false);
                    edtEmail.setEnabled(false);
                    edtSenha.setEnabled(false);
                    edtCodigo.setVisibility(View.VISIBLE);
                    btnConfirmarCodigo.setVisibility(View.VISIBLE);
                } else {
                    exibirErroServidor(response);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                btnCadastrar.setEnabled(true);
                btnCadastrar.setText("Solicitar Código por E-mail");
                Toast.makeText(CadastroActivity.this, "Erro de conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarCadastro() {
        String email = edtEmail.getText().toString().trim();
        String codigo = edtCodigo.getText().toString().trim();

        if (codigo.length() < 6) {
            Toast.makeText(this, "Digite o código de 6 dígitos!", Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirmarCodigo.setEnabled(false);
        btnConfirmarCodigo.setText("Validando...");

        JsonObject json = new JsonObject();
        json.addProperty("email", email);
        json.addProperty("codigo", codigo);

        apiService.confirmarCadastro(json).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                btnConfirmarCodigo.setEnabled(true);
                btnConfirmarCodigo.setText("Confirmar e Criar Conta");

                if (response.isSuccessful()) {
                    Toast.makeText(CadastroActivity.this, "Conta criada com sucesso!", Toast.LENGTH_LONG).show();
                    finish(); // Volta para a tela de login
                } else {
                    exibirErroServidor(response);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                btnConfirmarCodigo.setEnabled(true);
                btnConfirmarCodigo.setText("Confirmar e Criar Conta");
                Toast.makeText(CadastroActivity.this, "Erro de conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void exibirErroServidor(Response<ResponseBody> response) {
        try {
            String erroMsg = response.errorBody() != null ? response.errorBody().string() : "Desconhecido";
            Toast.makeText(CadastroActivity.this, "Erro " + response.code() + ": " + erroMsg, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(CadastroActivity.this, "Erro ao processar resposta do servidor.", Toast.LENGTH_SHORT).show();
        }
    }
}