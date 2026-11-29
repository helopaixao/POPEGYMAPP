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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.app.popegym.R;
import com.app.popegym.models.PlanoResponse;
import com.app.popegym.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PlanoFragment extends Fragment {
    private TextView txtNomePlano, txtStatusPlano, txtDetalhesPlano, txtHistoricoPagamentos;
    private Button btnPagarMensalidade;
    private ApiService apiService;
    private int alunoId = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_plano, container, false);

        if (requireActivity().getIntent() != null) {
            alunoId = requireActivity().getIntent().getIntExtra("ALUNO_ID", 1);
        }

        txtNomePlano = view.findViewById(R.id.txtNomePlano);
        txtStatusPlano = view.findViewById(R.id.txtStatusPlano);
        txtDetalhesPlano = view.findViewById(R.id.txtDetalhesPlano);
        txtHistoricoPagamentos = view.findViewById(R.id.txtHistoricoPagamentos);
        btnPagarMensalidade = view.findViewById(R.id.btnPagarMensalidade);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        carregarPlanoDoBanco();

        btnPagarMensalidade.setOnClickListener(v -> abrirGatewayPagamento());

        return view;
    }

    private void carregarPlanoDoBanco() {
        apiService.getPlanoAluno(alunoId).enqueue(new Callback<PlanoResponse>() {
            @Override
            public void onResponse(Call<PlanoResponse> call, Response<PlanoResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    PlanoResponse plano = response.body();
                    txtNomePlano.setText("Plano: " + plano.getNomePlano());
                    txtStatusPlano.setText("Status: " + plano.getStatus());
                    txtDetalhesPlano.setText("Valor: R$ " + plano.getValor() + "\nVencimento: " + plano.getDataVencimento());
                }
            }

            @Override
            public void onFailure(Call<PlanoResponse> call, Throwable t) {
                // Mantém os dados padrão na tela caso o aluno ainda não tenha matrícula no banco
            }
        });
    }

    private void abrirGatewayPagamento() {
        String[] opcoes = {"PIX (Aprovação Imediata)", "Cartão de Crédito"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Escolha a forma de pagamento")
                .setItems(opcoes, (dialog, which) -> {
                    Toast.makeText(getContext(), "Pagamento processado via " + opcoes[which] + "!", Toast.LENGTH_LONG).show();
                    txtStatusPlano.setText("Status: PAGO / EM DIA");
                    txtHistoricoPagamentos.setText("• Dez/2026 - R$ 99,90 (PAGO AGORA)\n" + txtHistoricoPagamentos.getText());
                })
                .show();
    }
}