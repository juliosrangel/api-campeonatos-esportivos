package br.edu.lp2.service;
import br.edu.lp2.dao.CrudDAO;
import java.util.*;
/** Regras simples de validação antes de acessar o banco. */
public class CrudService {
    private final CrudDAO dao=new CrudDAO();
    public CrudDAO dao() {return dao;}
    public void validar(CrudDAO.Definicao d,Map<String,Object> dados) {
        for(String obrigatoria:d.obrigatorias()) {
            Object v=dados.get(obrigatoria);
            if(v==null || (v instanceof String s && s.isBlank()))
                throw new IllegalArgumentException("Campo obrigatório: "+obrigatoria);
        }
        for(String campo:dados.keySet()) if(!d.colunas().contains(campo))
            throw new IllegalArgumentException("Campo desconhecido: "+campo);
        for(String campo:d.colunas()) if(campo.endsWith("_id") && dados.get(campo)!=null && !(dados.get(campo) instanceof Number))
            throw new IllegalArgumentException("O campo "+campo+" deve ser numérico");
        if(d.tabela().equals("partida") && dados.get("equipe_casa_id")!=null && Objects.equals(dados.get("equipe_casa_id"),dados.get("equipe_visitante_id")))
            throw new IllegalArgumentException("As equipes da partida devem ser diferentes");
    }
}
