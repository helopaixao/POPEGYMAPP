package com.app.popegym.models;

public class UsuarioResponse {
    private String mensagem;
    private UsuarioData usuario;

    public String getMensagem() { return mensagem; }
    public UsuarioData getUsuario() { return usuario; }

    public static class UsuarioData {
        private int id;
        private String nome;
        private String email;
        private String perfil;
        private int unidade_id;

        public int getId() { return id; }
        public String getNome() { return nome; }
        public String getEmail() { return email; }
        public String getPerfil() { return perfil; }
        public int getUnidadeId() { return unidade_id; }
    }
}