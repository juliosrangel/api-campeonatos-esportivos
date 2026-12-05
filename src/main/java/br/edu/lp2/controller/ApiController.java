package br.edu.lp2.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;
import br.edu.lp2.controller.handler.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Controller responsável pelo direcionamento
// das requisições para os Handlers.
public class ApiController implements HttpHandler {

    private final CrudService service =
        new CrudService();

    // Todos os objetos possuem o mesmo tipo de interface,
    // mas implementações diferentes.
    private final Map<String, RequisicaoHandler> handlers =
        Map.of(
            "GET", new GetHandler(service),
            "POST", new PostHandler(service),
            "PUT", new PutHandler(service),
            "DELETE", new DeleteHandler(service)
        );

    private final RequisicaoHandler associacaoHandler =
        new AssociacaoHandler(service);

    @Override
    public void handle(
        HttpExchange exchange
    ) throws IOException {

        try {

            // Divide a URL em partes.
            List<String> segmentos = new ArrayList<>();
            for (String segmento : exchange.getRequestURI().getPath().split("/")) {
                if (!segmento.isEmpty()) {
                    segmentos.add(segmento);
                }
            }
            String[] partes = segmentos.toArray(new String[0]);

            // Página inicial da API.
            if (partes.length == 0) {

                HttpUtil.responder(
                    exchange,
                    200,
                    Map.of(
                        "mensagem",
                        "API de campeonatos",

                        "recursos",
                        CrudDAO.ENTIDADES.keySet(),

                        "associacoes",
                        CrudDAO.ASSOCIACOES.keySet()
                    )
                );

                return;
            }

            String recurso = partes[0];
            String metodo = exchange.getRequestMethod();

            // Identifica a entidade solicitada.
            CrudDAO.Definicao definicao =
                CrudDAO.ENTIDADES.get(recurso);

            // Identifica uma associação N:N.
            CrudDAO.Definicao associacao =
                CrudDAO.ASSOCIACOES.get(recurso);

            // Verifica se o recurso existe.
            if (definicao == null
                    && associacao == null) {

                HttpUtil.responder(
                    exchange,
                    404,
                    Map.of(
                        "erro",
                        "Recurso não encontrado"
                    )
                );

                return;
            }

            // Variável do tipo da interface.
            RequisicaoHandler handler;

            if (associacao != null) {

                // Utiliza o Handler de associações.
                handler = associacaoHandler;

                definicao = associacao;

            } else {

                if (partes.length > 2) {

                    HttpUtil.responder(
                        exchange,
                        404,
                        Map.of(
                            "erro",
                            "Rota não encontrada"
                        )
                    );

                    return;
                }

                // Mantém a validação de IDs da API.
                if (partes.length == 2) {
                    Long.parseLong(partes[1]);
                }

                // Seleciona o Handler pelo método HTTP.
                handler = handlers.get(metodo);
            }

            // Verifica se o método é permitido.
            if (handler == null) {
                HttpUtil.metodoNaoPermitido(exchange);
                return;
            }

            // ===================================
            // POLIMORFISMO APLICADO NA EXECUÇÃO
            // ===================================
            // O mesmo método executa implementações
            // diferentes conforme o objeto selecionado.

            handler.handle(
                exchange,
                definicao,
                partes
            );

        } catch (NumberFormatException e) {

            HttpUtil.responder(
                exchange,
                400,
                Map.of("erro", "ID inválido")
            );

        } catch (IllegalArgumentException e) {

            HttpUtil.responder(
                exchange,
                400,
                Map.of("erro", e.getMessage())
            );

        } catch (SQLException e) {

            String estado = e.getSQLState();

            int status =
                estado != null
                && estado.startsWith("23")
                ? 409 : 500;

            HttpUtil.responder(
                exchange,
                status,
                Map.of(
                    "erro",
                    status == 409
                    ? "Conflito de dados ou relacionamento inválido"
                    : "Erro no banco de dados"
                )
            );

            e.printStackTrace();

        } catch (Exception e) {

            HttpUtil.responder(
                exchange,
                500,
                Map.of("erro", "Erro interno")
            );

            e.printStackTrace();
        }
    }
}