package br.edu.lp2.model;
public class Tecnico extends Pessoa {
    private Long equipeId;
    public Long getEquipeId() { return equipeId; }
    public void setEquipeId(Long equipeId) { this.equipeId = equipeId; }
    @Override public String getPapel() { return "TECNICO"; }
}
