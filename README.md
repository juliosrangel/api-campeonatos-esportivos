# API de Gestão de Campeonatos Esportivos — LP2

Trabalho individual em **Java 21**, com API REST sem frameworks, banco **H2 embarcado e persistente em arquivo**, JDBC e Maven.

## Contexto

Cadastro de equipes, jogadores, técnicos, campeonatos e partidas. Também permite inscrever equipes em campeonatos e registrar jogadores participantes de partidas.

## Relacionamentos

- **1:N** — Uma equipe possui vários jogadores (`jogador.equipe_id`).
- **1:N** — Um campeonato possui várias partidas (`partida.campeonato_id`).
- **N:N** — Equipes e campeonatos, por meio da tabela `equipe_campeonato`.
- **N:N** — Jogadores e partidas, por meio da tabela `jogador_partida`.

Há ainda o relacionamento entre equipes e técnicos e referências às equipes mandante e visitante em partidas.

## Orientação a objetos

- **Abstração:** classe abstrata `Pessoa` e interface `RequisicaoHandler`.
- **Encapsulamento:** atributos privados, acessados por getters e setters quando necessário.
- **Herança:** `Jogador` e `Tecnico` estendem `Pessoa`.
- **Polimorfismo:** diferentes implementações da interface `RequisicaoHandler` são utilizadas efetivamente no processamento das requisições HTTP. As subclasses de `Pessoa` também sobrescrevem o método `getPapel()`.
- **Separação de responsabilidades:** cada camada possui uma responsabilidade específica.
- **Reutilização:** operações de persistência centralizadas no `CrudDAO` e operações HTTP compartilhadas pelo `HttpUtil`.
- **Baixo acoplamento:** o Controller utiliza a interface `RequisicaoHandler` para executar os comportamentos dos Handlers.

## Arquitetura da aplicação

A aplicação é organizada nas seguintes camadas:

| Camada | Responsabilidade |
|---|---|
| Controller | Receber requisições HTTP e direcioná-las ao Handler adequado. |
| Handler | Processar as operações HTTP conforme sua responsabilidade. |
| Service | Validar os dados recebidos. |
| DAO | Executar operações SQL utilizando JDBC. |
| Database | Gerenciar a conexão e a estrutura do banco H2. |
| Model | Representar as entidades do domínio. |

## Handlers

O Controller delega o processamento das requisições para implementações específicas da interface `RequisicaoHandler`.

| Componente | Responsabilidade |
|---|---|
| RequisicaoHandler | Definir o contrato comum dos Handlers. |
| GetHandler | Consultar registros individualmente ou em lista. |
| PostHandler | Validar e criar registros. |
| PutHandler | Validar e atualizar registros. |
| DeleteHandler | Excluir registros. |
| AssociacaoHandler | Consultar, criar e excluir relacionamentos N:N. |
| HttpUtil | Centralizar operações auxiliares de HTTP e JSON. |

## Polimorfismo aplicado

Os Handlers implementam a mesma interface, `RequisicaoHandler`, mas possuem comportamentos diferentes.

O Controller seleciona a implementação adequada conforme o método HTTP e o recurso solicitado, utilizando uma referência do tipo `RequisicaoHandler`.

A chamada `handler.handle(exchange, definicao, partes)` executa a implementação correspondente ao objeto selecionado em tempo de execução.

Dessa forma, o polimorfismo é utilizado efetivamente no fluxo principal da aplicação, reduzindo a concentração de responsabilidades no Controller.

O CRUD continua utilizando mapas de dados e definições genéricas de entidades para evitar a duplicação das operações de persistência. Jogador e Tecnico são instanciados no DAO durante criação e atualização, utilizando os métodos herdados de Pessoa. As consultas continuam retornando mapas.

## Pré-requisitos

- OpenJDK **21 ou superior** (`java -version`).
- Apache Maven (`mvn -version`).

## Compilar e executar

Abra o terminal na pasta que contém o arquivo `pom.xml` e execute:

    mvn clean package
    java -jar target/api-campeonatos-esportivos-1.0.0.jar

A API estará disponível em `http://localhost:8080`.

Para interromper a execução, pressione `Ctrl+C`.

Na primeira execução, a pasta `data/` será criada com os arquivos do H2. O banco não é in-memory. Reiniciar o servidor não apaga os dados.

A pasta `data/` é ignorada pelo Git.

## Endpoints CRUD

| Recurso | GET lista | GET por ID | POST | PUT por ID | DELETE por ID |
|---|---|---|---|---|---|
| Equipes | `/equipes` | `/equipes/1` | `/equipes` | `/equipes/1` | `/equipes/1` |
| Jogadores | `/jogadores` | `/jogadores/1` | `/jogadores` | `/jogadores/1` | `/jogadores/1` |
| Técnicos | `/tecnicos` | `/tecnicos/1` | `/tecnicos` | `/tecnicos/1` | `/tecnicos/1` |
| Campeonatos | `/campeonatos` | `/campeonatos/1` | `/campeonatos` | `/campeonatos/1` | `/campeonatos/1` |
| Partidas | `/partidas` | `/partidas/1` | `/partidas` | `/partidas/1` | `/partidas/1` |

O método PUT substitui os campos editáveis. Os campos obrigatórios e os demais campos que devem ser mantidos precisam ser enviados na requisição.

Os IDs são gerados automaticamente.

## Relacionamentos N:N

### Inscrições

- `GET /inscricoes` — Lista equipes inscritas nos campeonatos.
- `POST /inscricoes` — Cria uma inscrição.
- `DELETE /inscricoes/1/1` — Remove a inscrição da equipe 1 no campeonato 1.

Exemplo de JSON:

    {"equipe_id": 1, "campeonato_id": 1}

### Participações

- `GET /participacoes` — Lista jogadores participantes de partidas.
- `POST /participacoes` — Cria uma participação.
- `DELETE /participacoes/1/1` — Remove o jogador 1 da partida 1.

Exemplo de JSON:

    {"jogador_id": 1, "partida_id": 1}

Os IDs devem existir nas tabelas de origem. Registros referenciados por outros não podem ser excluídos sem remover primeiro as dependências.

## Exemplo de teste no PowerShell

Abra outro terminal, mantendo a API em execução. Execute os comandos na ordem apresentada:

    $equipe = Invoke-RestMethod "http://localhost:8080/equipes" -Method POST -ContentType "application/json" -Body '{"nome":"Equipe Teste","cidade":"SJC"}'

    $camp = Invoke-RestMethod "http://localhost:8080/campeonatos" -Method POST -ContentType "application/json" -Body '{"nome":"Copa Regional","modalidade":"Basquete"}'

    $jog = Invoke-RestMethod "http://localhost:8080/jogadores" -Method POST -ContentType "application/json" -Body (@{nome="Carlos"; equipe_id=$equipe.id; numero=23} | ConvertTo-Json)

    $part = Invoke-RestMethod "http://localhost:8080/partidas" -Method POST -ContentType "application/json" -Body (@{nome="Partida Teste"; campeonato_id=$camp.id} | ConvertTo-Json)

    Invoke-RestMethod "http://localhost:8080/inscricoes" -Method POST -ContentType "application/json" -Body (@{equipe_id=$equipe.id; campeonato_id=$camp.id} | ConvertTo-Json)

    Invoke-RestMethod "http://localhost:8080/participacoes" -Method POST -ContentType "application/json" -Body (@{jogador_id=$jog.id; partida_id=$part.id} | ConvertTo-Json)

    Invoke-RestMethod "http://localhost:8080/inscricoes"

    Invoke-RestMethod "http://localhost:8080/participacoes"

## HTTP e erros

| Código | Descrição |
|---|---|
| 200 | Leitura, atualização ou exclusão realizada. |
| 201 | Criação realizada. |
| 400 | Requisição inválida ou campo obrigatório ausente. |
| 404 | Recurso ou registro não encontrado. |
| 405 | Método não permitido na rota. |
| 409 | Violação de integridade referencial ou associação duplicada. |
| 500 | Falha interna. |

## Estrutura do projeto

    src/main/java/br/edu/lp2/
    ├── App.java
    ├── controller/
    │   ├── ApiController.java
    │   └── handler/
    │       ├── RequisicaoHandler.java
    │       ├── GetHandler.java
    │       ├── PostHandler.java
    │       ├── PutHandler.java
    │       ├── DeleteHandler.java
    │       ├── AssociacaoHandler.java
    │       └── HttpUtil.java
    ├── dao/
    │   └── CrudDAO.java
    ├── database/
    │   └── Database.java
    ├── model/
    │   ├── Pessoa.java
    │   ├── Jogador.java
    │   ├── Tecnico.java
    │   ├── Equipe.java
    │   ├── Campeonato.java
    │   └── Partida.java
    └── service/
        └── CrudService.java

## Tecnologias utilizadas

- Java 21
- HttpServer do JDK
- JDBC
- H2 Database
- Jackson
- Apache Maven
- Git e GitHub

## Projeto acadêmico

Trabalho individual desenvolvido para a disciplina de Linguagem de Programação II (LP2), utilizando orientação a objetos, API REST, persistência de dados e separação de responsabilidades, sem frameworks de desenvolvimento de APIs REST.	