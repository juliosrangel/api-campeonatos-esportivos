package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;

import java.util.Map;

// Responsável pela exclusão de registros.
public class DeleteHandler implements RequisicaoHandler {

    private final CrudService service;

    public DeleteHandler(CrudService service) {
        this.service = service;
    }

    @Override
    public void handle(
        HttpExchange exchange,
        CrudDAO.Definicao definicao,
        String[] partes
    ) throws Exception {

        // DELETE exige um ID na URL.
        if (partes.length != 2) {
            HttpUtil.metodoNaoPermitido(exchange);
            return;
        }

        long id = Long.parseLong(partes[1]);

        boolean excluido =
            service.dao().excluir(definicao, id);

        if (excluido) {

            HttpUtil.responder(
                exchange,
                200,
                Map.of(
                    "mensagem",
                    "Excluído com sucesso"
                )
            );

        } else {

            HttpUtil.responder(
                exchange,
                404,
                Map.of(
                    "erro",
                    "Registro não encontrado"
                )
            );
        }
    }
}