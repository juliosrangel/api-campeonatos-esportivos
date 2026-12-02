package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;

import java.util.Map;

// Responsável pelo cadastro de registros.
public class PostHandler implements RequisicaoHandler {

    private final CrudService service;

    public PostHandler(CrudService service) {
        this.service = service;
    }

    @Override
    public void handle(
        HttpExchange exchange,
        CrudDAO.Definicao definicao,
        String[] partes
    ) throws Exception {

        // POST deve ser realizado sem ID na URL.
        if (partes.length != 1) {
            HttpUtil.metodoNaoPermitido(exchange);
            return;
        }

        // Recebe os dados enviados pelo cliente.
        Map<String, Object> dados =
            HttpUtil.corpo(exchange);

        // Valida os campos obrigatórios.
        service.validar(definicao, dados);

        // Insere o registro no banco.
        Map<String, Object> resultado =
            service.dao().criar(definicao, dados);

        // HTTP 201: registro criado.
        HttpUtil.responder(
            exchange,
            201,
            resultado
        );
    }
}