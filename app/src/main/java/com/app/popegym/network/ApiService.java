package com.app.popegym.network;

import com.app.popegym.models.LoginRequest;
import com.app.popegym.models.PlanoResponse;
import com.app.popegym.models.TreinoResponse;
import com.app.popegym.models.UsuarioResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/login")
    Call<UsuarioResponse> login(@Body LoginRequest request);

    @POST("api/solicitar-cadastro")
    Call<ResponseBody> solicitarCadastro(@Body JsonObject request);

    @POST("api/confirmar-cadastro")
    Call<ResponseBody> confirmarCadastro(@Body JsonObject request);

    @POST("api/enviar-codigo")
    Call<ResponseBody> enviarCodigoRecuperacao(@Body JsonObject request);

    @POST("api/validar-e-alterar")
    Call<ResponseBody> validarEAlterarSenha(@Body JsonObject request);

    @GET("api/treinos/{alunoId}")
    Call<TreinoResponse> getTreinos(@Path("alunoId") int alunoId);

    @GET("api/plano/{alunoId}")
    Call<PlanoResponse> getPlanoAluno(@Path("alunoId") int alunoId);

    @POST("api/checkin")
    Call<JsonObject> fazerCheckin(@Body JsonObject request);

    @GET("api/avisos")
    Call<JsonObject> getAvisos();

    @GET("api/aulas")
    Call<JsonArray> getAulas();

    @POST("api/aulas/inscrever")
    Call<ResponseBody> inscreverAula(@Body JsonObject request);

    @POST("api/aulas/cancelar")
    Call<ResponseBody> cancelarAula(@Body JsonObject request);

    @GET("api/aulas/minhas/{alunoId}")
    Call<JsonArray> getAulasInscritas(@Path("alunoId") int alunoId);

    @GET("api/planos")
    Call<JsonArray> getPlanosDisponiveis();

    @POST("api/alunos/cancelar-plano")
    Call<ResponseBody> cancelarPlano(@Body JsonObject body);

    @GET("api/pagamentos/{alunoId}")
    Call<JsonArray> getHistoricoPagamentos(@Path("alunoId") int alunoId);

    @GET("api/mensagens/{alunoId}")
    Call<JsonArray> getMensagensAcademia(@Path("alunoId") int alunoId);

    @POST("api/pagamentos/processar")
    Call<ResponseBody> processarPagamento(@Body JsonObject body);

    @POST("api/pagamentos/gerar-pix")
    Call<JsonObject> gerarPix(@Body JsonObject body);

    @GET("api/evolucao/{alunoId}")
    Call<JsonArray> getHistoricoEvolucao(@Path("alunoId") int alunoId);

    @GET("api/usuarios/plano/{alunoId}")
    Call<JsonObject> getPlanoDoAluno(@Path("alunoId") int alunoId);
}