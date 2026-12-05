# Guia rápido de gravação (15–20 minutos sugeridos)

Use como roteiro de estudo, não como texto para decorar. Abra o código no editor e mantenha desktop e câmera visíveis. Não mostre senhas ou notificações pessoais.

## 1. Início (2 minutos)
Abra App.java. Explique main: Database.inicializar cria tabelas se não existirem; HttpServer.create abre a porta 8080; createContext associa as rotas ao ApiController; start inicia o servidor. O H2 usa arquivo em data/ e preserva os dados.

## 2. Orientação a objetos (4 minutos)
Abra Pessoa, Jogador e Tecnico. Pessoa é abstrata: representa características comuns e não é instanciada diretamente. Atributos privados e getters/setters exemplificam encapsulamento. Jogador e Tecnico usam extends Pessoa: herdam getNome/setNome e getId/setId. Abra CrudDAO.preencherEntidade e mostre new Jogador(), setNome e getNome realmente usados para gravar o nome no banco. getPapel é sobrescrito, mas não é chamado pelo fluxo HTTP.

Abra RequisicaoHandler, PostHandler, GetHandler e ApiController. A interface define um contrato comum. O mapa handlers associa verbos HTTP a objetos. A variável handler tem tipo RequisicaoHandler; handler.handle(...) executa o método da implementação escolhida em tempo de execução: polimorfismo. Cada handler tem uma responsabilidade.

## 3. Relacionamento (2 minutos)
Abra Database.inicializar. equipe.id é chave primária; jogador.equipe_id é chave estrangeira obrigatória. Uma equipe pode ter vários jogadores, cada jogador pertence a uma equipe. H2 impede referência inexistente. Não confunda relacionamento entre tabelas com herança Java.

## 4. Persistência (4 minutos)
Abra ApiController.handle: divide a rota, encontra a definição de jogadores, seleciona PostHandler. PostHandler chama HttpUtil.corpo (JSON para Map), CrudService.validar (obrigatórios, campos conhecidos e relacionamentos) e CrudDAO.criar. A definição fornece tabela e colunas; criar monta INSERT com três marcadores ?. Database.conectar abre JDBC; preencherEntidade cria Jogador, usa setters e getters e preenche PreparedStatement. executeUpdate grava; getGeneratedKeys obtém ID; buscar consulta o registro criado; HttpUtil.responder envia JSON com HTTP 201. SQL resultante: INSERT INTO jogador (nome,equipe_id,numero) VALUES (?,?,?). Os valores não são concatenados ao SQL.

## 5. Consulta (3 minutos)
GET /jogadores/{id}: Controller seleciona GetHandler; este converte ID e chama CrudDAO.buscar. SQL SELECT * FROM jogador WHERE id=?; setLong preenche ID; executeQuery retorna ResultSet; rs.next verifica existência; linha transforma colunas em Map; HttpUtil.responder retorna JSON 200 ou 404. A consulta não instancia Jogador; seja transparente sobre isso.

## 6. Demonstração no mesmo vídeo (4 minutos)
Na pasta do projeto, execute:

```powershell
mvn clean package
java -jar target/api-campeonatos-esportivos-1.0.0.jar
```

Em outro PowerShell, execute linha por linha:

```powershell
$equipe = Invoke-RestMethod 'http://localhost:8080/equipes' -Method POST -ContentType 'application/json' -Body '{"nome":"Equipe Demonstracao","cidade":"SJC"}'
$equipe
$jogador = Invoke-RestMethod 'http://localhost:8080/jogadores' -Method POST -ContentType 'application/json' -Body (@{nome='Carlos'; equipe_id=$equipe.id; numero=23} | ConvertTo-Json)
$jogador
Invoke-RestMethod "http://localhost:8080/jogadores/$($jogador.id)" | ConvertTo-Json
Invoke-RestMethod "http://localhost:8080/jogadores/$($jogador.id)" -Method PUT -ContentType 'application/json' -Body (@{nome='Carlos Silva'; equipe_id=$equipe.id; numero=24} | ConvertTo-Json)
Invoke-RestMethod "http://localhost:8080/jogadores/$($jogador.id)" | ConvertTo-Json
```

Mostre o ID da equipe no jogador e explique os resultados. Se desejar limpar depois, exclua primeiro o jogador e depois a equipe, usando os IDs das variáveis. Não repita POST sem necessidade.

## 7. Entrega
Grave desktop e câmera juntos. Envie ao OneDrive institucional, compartilhe com o professor e confira a permissão de acesso antes de enviar o link.
