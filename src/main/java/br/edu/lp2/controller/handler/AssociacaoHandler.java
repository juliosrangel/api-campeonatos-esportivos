package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;

import java.util.Map;

// Responsável pelos relacionamentos muitos para muitos.
public class AssociacaoHandler
        implements RequisicaoHandler {

    private final CrudService service;

    public AssociacaoHandler(CrudService service) {
        this.service = service;
    }

    @Override
    public void handle(
        HttpExchange exchange,
        CrudDAO.Definicao definicao,
        String[] partes
    ) throws Exception {

        String metodo = exchange.getRequestMethod();

        // Consulta todas as associações.
        if (metodo.equals("GET")
                && partes.length == 1) {

            HttpUtil.responder(
                exchange,
                200,
                service.dao().listar(definicao)
            );

            return;
        }

        // Cria uma nova associação.
        if (metodo.equals("POST")
                && partes.length == 1) {

            Map<String, Object> dados =
                HttpUtil.corpo(exchange);

            service.validar(definicao, dados);

            service.dao().associar(definicao, dados);

            HttpUtil.responder(
                exchange,
                201,
                dados
            );

            return;
        }

        // Remove uma associação pelos dois IDs.
        if (metodo.equals("DELETE")
                && partes.length == 3) {

            long id1 = Long.parseLong(partes[1]);
            long id2 = Long.parseLong(partes[2]);

            boolean removido =
                service.dao().desassociar(
                    definicao,
                    id1,
                    id2
                );

            if (removido) {

                HttpUtil.responder(
                    exchange,
                    200,
                    Map.of(
                        "mensagem",
                        "Associação removida"
                    )
                );

            } else {

                HttpUtil.responder(
                    exchange,
                    404,
                    Map.of(
                        "erro",
                        "Associação não encontrada"
                    )
                );
            }

            return;
        }

        HttpUtil.metodoNaoPermitido(exchange);
    }
}