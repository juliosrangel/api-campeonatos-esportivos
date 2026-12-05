package br.edu.lp2.service;

import br.edu.lp2.dao.CrudDAO;
import java.util.Map;
import java.util.Objects;

public class CrudService {
    private final CrudDAO dao = new CrudDAO();

    public CrudDAO dao() {
        return dao;
    }

    public void validar(CrudDAO.Definicao d, Map<String,Object> dados) {
        validarObrigatorios(d, dados);
        validarCampos(d, dados);
        validarRelacionamentos(d, dados);
    }

    private void validarObrigatorios(CrudDAO.Definicao d, Map<String,Object> dados) {
        for (String campo : d.obrigatorias()) {
            Object valor = dados.get(campo);
            if (valor == null || (valor instanceof String && ((String) valor).isBlank())) {
                throw new IllegalArgumentException("Campo obrigatório: " + campo);
            }
        }
    }

    private void validarCampos(CrudDAO.Definicao d, Map<String,Object> dados) {
        for (String campo : dados.keySet()) {
            if (!d.colunas().contains(campo)) {
                throw new IllegalArgumentException("Campo desconhecido: " + campo);
            }
            if (campo.endsWith("_id") && dados.get(campo) != null
                    && !(dados.get(campo) instanceof Number)) {
                throw new IllegalArgumentException("O campo " + campo + " deve ser numérico");
            }
        }
    }

    private void validarRelacionamentos(CrudDAO.Definicao d, Map<String,Object> dados) {
        if (d.tabela().equals("partida")) {
            Object casa = dados.get("equipe_casa_id");
            Object visitante = dados.get("equipe_visitante_id");
            if (casa != null && Objects.equals(casa, visitante)) {
                throw new IllegalArgumentException("As equipes da partida devem ser diferentes");
            }
        }
    }
}
