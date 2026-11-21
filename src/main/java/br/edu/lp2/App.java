package br.edu.lp2;
import br.edu.lp2.database.Database;
import br.edu.lp2.controller.ApiController;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
public class App {
    public static void main(String[] args) throws Exception {
        Database.inicializar();
        HttpServer server=HttpServer.create(new InetSocketAddress(8080),0);
        server.createContext("/",new ApiController());
        server.start();
        System.out.println("API de Campeonatos iniciada em http://localhost:8080");
        System.out.println("Pressione Ctrl+C para encerrar.");
    }
}
