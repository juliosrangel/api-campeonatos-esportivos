package br.edu.lp2.model;
public class Campeonato {
    private Long id;
    private String nome;
    private String modalidade;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getModalidade() { return modalidade; }
    public void setModalidade(String value) { this.modalidade = value; }
}
