package br.edu.lp2.dao;
import br.edu.lp2.database.Database;
import java.sql.*;
import java.util.*;
/** Acesso ao banco por JDBC, sem ORM ou framework. */
public class CrudDAO {
    public record Definicao(String tabela, List<String> colunas, List<String> obrigatorias) {}
    public static final Map<String, Definicao> ENTIDADES = Map.of(
        "equipes", new Definicao("equipe", List.of("nome", "cidade"), List.of("nome")),
        "campeonatos", new Definicao("campeonato", List.of("nome", "modalidade"), List.of("nome")),
        "jogadores", new Definicao("jogador", List.of("nome", "equipe_id", "numero"), List.of("nome", "equipe_id")),
        "tecnicos", new Definicao("tecnico", List.of("nome", "equipe_id"), List.of("nome", "equipe_id")),
        "partidas", new Definicao("partida", List.of("nome", "campeonato_id", "data_partida", "equipe_casa_id", "equipe_visitante_id"), List.of("nome", "campeonato_id"))
    );
    public static final Map<String, Definicao> ASSOCIACOES = Map.of(
        "inscricoes", new Definicao("equipe_campeonato", List.of("equipe_id", "campeonato_id"), List.of("equipe_id", "campeonato_id")),
        "participacoes", new Definicao("jogador_partida", List.of("jogador_id", "partida_id"), List.of("jogador_id", "partida_id"))
    );
    private Map<String,Object> linha(ResultSet rs) throws SQLException {
        Map<String,Object> out = new LinkedHashMap<>();
        ResultSetMetaData md = rs.getMetaData();
        for (int i=1;i<=md.getColumnCount();i++) out.put(md.getColumnLabel(i).toLowerCase(),rs.getObject(i));
        return out;
    }
    public List<Map<String,Object>> listar(Definicao d) throws SQLException {
        List<Map<String,Object>> out=new ArrayList<>();
        try(Connection c=Database.conectar(); PreparedStatement p=c.prepareStatement("SELECT * FROM "+d.tabela()+" ORDER BY "+(d.colunas().size()==2 && ASSOCIACOES.containsValue(d)?d.colunas().get(0):"id"));ResultSet rs=p.executeQuery()) {
            while(rs.next()) out.add(linha(rs));
        }
        return out;
    }
    public Map<String,Object> buscar(Definicao d,long id) throws SQLException {
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("SELECT * FROM "+d.tabela()+" WHERE id=?")) {
            p.setLong(1,id);
            try(ResultSet rs=p.executeQuery()) { return rs.next()?linha(rs):null; }
        }
    }
    public Map<String,Object> criar(Definicao d,Map<String,Object> dados) throws SQLException {
        String cols=String.join(",",d.colunas());
        String params=String.join(",",Collections.nCopies(d.colunas().size(),"?"));
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("INSERT INTO "+d.tabela()+" ("+cols+") VALUES ("+params+")",Statement.RETURN_GENERATED_KEYS)) {
            preencher(p,d.colunas(),dados);p.executeUpdate();
            try(ResultSet rs=p.getGeneratedKeys()) { if(rs.next()) return buscar(d,rs.getLong(1)); }
        }
        throw new SQLException("Não foi possível obter o ID criado");
    }
    public Map<String,Object> atualizar(Definicao d,long id,Map<String,Object> dados) throws SQLException {
        String set=String.join(",",d.colunas().stream().map(x->x+"=?").toList());
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("UPDATE "+d.tabela()+" SET "+set+" WHERE id=?")) {
            preencher(p,d.colunas(),dados);p.setLong(d.colunas().size()+1,id);
            return p.executeUpdate()==0?null:buscar(d,id);
        }
    }
    public boolean excluir(Definicao d,long id) throws SQLException {
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("DELETE FROM "+d.tabela()+" WHERE id=?")) {
            p.setLong(1,id);return p.executeUpdate()>0;
        }
    }
    public boolean associar(Definicao d,Map<String,Object> dados) throws SQLException {
        String sql="INSERT INTO "+d.tabela()+" ("+String.join(",",d.colunas())+") VALUES (?,?)";
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement(sql)) {
            preencher(p,d.colunas(),dados);return p.executeUpdate()>0;
        }
    }
    public boolean desassociar(Definicao d,long a,long b) throws SQLException {
        String sql="DELETE FROM "+d.tabela()+" WHERE "+d.colunas().get(0)+"=? AND "+d.colunas().get(1)+"=?";
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement(sql)) {
            p.setLong(1,a);p.setLong(2,b);return p.executeUpdate()>0;
        }
    }
    private void preencher(PreparedStatement p,List<String> colunas,Map<String,Object> dados) throws SQLException {
        for(int i=0;i<colunas.size();i++) p.setObject(i+1,dados.get(colunas.get(i)));
    }
}
