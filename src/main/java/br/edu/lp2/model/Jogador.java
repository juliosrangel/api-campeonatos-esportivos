package br.edu.lp2.model;
public class Jogador extends Pessoa {
    private Long equipeId;
    private Integer numero;
    public Long getEquipeId() { return equipeId; }
    public void setEquipeId(Long equipeId) { this.equipeId = equipeId; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    @Override public String getPapel() { return "JOGADOR"; }
}
