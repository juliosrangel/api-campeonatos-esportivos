package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import br.edu.lp2.dao.CrudDAO;

// Contrato comum para todos os Handlers.
public interface RequisicaoHandler {

    void handle(
        HttpExchange exchange,
        CrudDAO.Definicao definicao,
        String[] partes
    ) throws Exception;
}