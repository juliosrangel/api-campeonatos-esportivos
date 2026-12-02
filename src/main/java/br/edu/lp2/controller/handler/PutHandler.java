package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;

import java.util.Map;

// Responsável pela atualização de registros.
public class PutHandler implements RequisicaoHandler {

    private final CrudService service;

    public PutHandler(CrudService service) {
        this.service = service;
    }

    @Override
    public void handle(
        HttpExchange exchange,
        CrudDAO.Definicao definicao,
        String[] partes
    ) throws Exception {

        // PUT exige um ID na URL.
        if (partes.length != 2) {
            HttpUtil.metodoNaoPermitido(exchange);
            return;
        }

        long id = Long.parseLong(partes[1]);

        Map<String, Object> dados =
            HttpUtil.corpo(exchange);

        // Valida os novos dados.
        service.validar(definicao, dados);

        // Atualiza o registro no banco.
        Map<String, Object> resultado =
            service.dao().atualizar(
                definicao,
                id,
                dados
            );

        if (resultado == null) {

            HttpUtil.responder(
                exchange,
                404,
                Map.of("erro", "Registro não encontrado")
            );

        } else {

            HttpUtil.responder(
                exchange,
                200,
                resultado
            );
        }
    }
}