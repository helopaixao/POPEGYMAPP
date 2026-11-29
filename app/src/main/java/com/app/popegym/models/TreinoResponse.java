package com.app.popegym.models;
import java.util.List;

public class TreinoResponse {
    private List<TreinoItem> treinos;
    public List<TreinoItem> getTreinos() { return treinos; }

    public static class TreinoItem {
        private int treino_id;
        private String nome_ficha;
        private String objetivo;
        private int exercicio_id;
        private String nome_exercicio;
        private int series;
        private String repeticoes;
        private double carga_kg;
        private String observacoes;

        public String getNomeFicha() { return nome_ficha; }
        public String getObjetivo() { return objetivo; }
        public String getNomeExercicio() { return nome_exercicio; }
        public int getSeries() { return series; }
        public String getRepeticoes() { return repeticoes; }
        public double getCargaKg() { return carga_kg; }
        public String getObservacoes() { return observacoes; }
    }
}