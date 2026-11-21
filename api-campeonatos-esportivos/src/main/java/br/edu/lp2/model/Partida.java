package br.edu.lp2.model;
public class Partida {
    private Long id;
    private String nome;
    private Long campeonatoId;
    private String dataPartida;
    private Long equipeCasaId;
    private Long equipeVisitanteId;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Long getCampeonatoId() { return campeonatoId; }
    public void setCampeonatoId(Long value) { this.campeonatoId = value; }
    public String getDataPartida() { return dataPartida; }
    public void setDataPartida(String value) { this.dataPartida = value; }
    public Long getEquipeCasaId() { return equipeCasaId; }
    public void setEquipeCasaId(Long value) { this.equipeCasaId = value; }
    public Long getEquipeVisitanteId() { return equipeVisitanteId; }
    public void setEquipeVisitanteId(Long value) { this.equipeVisitanteId = value; }
}
