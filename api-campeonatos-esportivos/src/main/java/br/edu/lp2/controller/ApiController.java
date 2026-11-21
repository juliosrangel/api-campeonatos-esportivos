package br.edu.lp2.controller;
import com.sun.net.httpserver.*;
import br.edu.lp2.dao.CrudDAO;
import br.edu.lp2.service.CrudService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.*;
/** Um controlador REST simples usando apenas HttpServer do JDK. */
public class ApiController implements HttpHandler {
    private final CrudService service=new CrudService();
    private final ObjectMapper json=new ObjectMapper();
    @Override public void handle(HttpExchange x) throws IOException {
        try {
            String[] partes=Arrays.stream(x.getRequestURI().getPath().split("/")).filter(s->!s.isEmpty()).toArray(String[]::new);
            if(partes.length==0) { responder(x,200,Map.of("mensagem","API de campeonatos","recursos",CrudDAO.ENTIDADES.keySet(),"associacoes",CrudDAO.ASSOCIACOES.keySet()));return; }
            String recurso=partes[0];String metodo=x.getRequestMethod();
            CrudDAO.Definicao d=CrudDAO.ENTIDADES.get(recurso);
            CrudDAO.Definicao a=CrudDAO.ASSOCIACOES.get(recurso);
            if(d==null && a==null) {responder(x,404,Map.of("erro","Recurso não encontrado"));return;}
            if(a!=null) {associacao(x,a,metodo,partes);return;}
            if(partes.length>2) {responder(x,404,Map.of("erro","Rota não encontrada"));return;}
            Long id=partes.length==2?Long.parseLong(partes[1]):null;
            if(metodo.equals("GET") && id==null) responder(x,200,service.dao().listar(d));
            else if(metodo.equals("GET")) {Map<String,Object> r=service.dao().buscar(d,id);responder(x,r==null?404:200,r==null?Map.of("erro","Registro não encontrado"):r);}
            else if(metodo.equals("POST") && id==null) {Map<String,Object> body=corpo(x);service.validar(d,body);responder(x,201,service.dao().criar(d,body));}
            else if(metodo.equals("PUT") && id!=null) {Map<String,Object> body=corpo(x);service.validar(d,body);Map<String,Object> r=service.dao().atualizar(d,id,body);responder(x,r==null?404:200,r==null?Map.of("erro","Registro não encontrado"):r);}
            else if(metodo.equals("DELETE") && id!=null) {boolean ok=service.dao().excluir(d,id);responder(x,ok?200:404,Map.of(ok?"mensagem":"erro",ok?"Excluído com sucesso":"Registro não encontrado"));}
            else responder(x,405,Map.of("erro","Método não permitido nesta rota"));
        } catch(NumberFormatException e) {responder(x,400,Map.of("erro","ID inválido"));}
          catch(IllegalArgumentException e) {responder(x,400,Map.of("erro",e.getMessage()));}
          catch(SQLException e) {
            String estado=e.getSQLState();int status=estado!=null && estado.startsWith("23")?409:500;
            responder(x,status,Map.of("erro",status==409?"Conflito de dados ou relacionamento inválido":"Erro no banco de dados"));
            e.printStackTrace();
          } catch(Exception e) {responder(x,500,Map.of("erro","Erro interno"));e.printStackTrace();}
    }
    private void associacao(HttpExchange x,CrudDAO.Definicao d,String metodo,String[] partes) throws Exception {
        if(metodo.equals("GET") && partes.length==1) {responder(x,200,service.dao().listar(d));return;}
        if(metodo.equals("POST") && partes.length==1) {Map<String,Object> b=corpo(x);service.validar(d,b);service.dao().associar(d,b);responder(x,201,b);return;}
        if(metodo.equals("DELETE") && partes.length==3) {
            boolean ok=service.dao().desassociar(d,Long.parseLong(partes[1]),Long.parseLong(partes[2]));
            responder(x,ok?200:404,Map.of(ok?"mensagem":"erro",ok?"Associação removida":"Associação não encontrada"));return;
        }
        responder(x,405,Map.of("erro","Use GET, POST ou DELETE /recurso/id1/id2"));
    }
    private Map<String,Object> corpo(HttpExchange x) throws IOException {
        byte[] bytes=x.getRequestBody().readAllBytes();
        if(bytes.length==0) throw new IllegalArgumentException("JSON obrigatório");
        try {return json.readValue(bytes,new TypeReference<Map<String,Object>>(){});}
        catch(Exception e) {throw new IllegalArgumentException("JSON inválido");}
    }
    private void responder(HttpExchange x,int status,Object body) throws IOException {
        byte[] bytes=json.writeValueAsBytes(body);
        x.getResponseHeaders().set("Content-Type","application/json; charset=UTF-8");
        x.sendResponseHeaders(status,bytes.length);
        try(OutputStream os=x.getResponseBody()){os.write(bytes);}
    }
}
