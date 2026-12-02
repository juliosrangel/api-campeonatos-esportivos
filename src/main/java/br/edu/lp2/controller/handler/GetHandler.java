package br.edu.lp2.controller.handler;

import com.sun.net.httpserver.HttpExchange;
import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;

import java.util.Map;

// Responsável pelas consultas.
public class GetHandler implements RequisicaoHandler {

    private final CrudService service;

    public GetHandler(CrudService service) {
        this.service = service;
    }

    @Override
    public void handle(
        HttpExchange exchange,
        CrudDAO.Definicao definicao,
        String[] partes
    ) throws Exception {

        // GET /equipes
        // Consulta todos os registros.
        if (partes.length == 1) {

            HttpUtil.responder(
                exchange,
                200,
                service.dao().listar(definicao)
            );

            return;
        }

        // GET /equipes/1
        // Consulta um registro pelo ID.
        long id = Long.parseLong(partes[1]);

        Map<String, Object> resultado =
            service.dao().buscar(definicao, id);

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