package br.edu.lp2.model;
/** Abstração: características compartilhadas por jogadores e técnicos. */
public abstract class Pessoa {
    private Long id;
    private String nome;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    /** Polimorfismo: cada subclasse responde de forma diferente. */
    public abstract String getPapel();
}
