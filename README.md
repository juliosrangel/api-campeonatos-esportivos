# API de Gestão de Campeonatos Esportivos — LP2

Trabalho individual em **Java 21**, com API REST sem frameworks, banco **H2 embarcado e persistente em arquivo**, JDBC e Maven.

## Contexto

Cadastro de equipes, jogadores, técnicos, campeonatos e partidas. Também permite inscrever equipes em campeonatos e registrar jogadores participantes de partidas.

## Relacionamentos

- **1:N** `equipe (1) → jogador (N)` por `jogador.equipe_id`.
- **1:N** `campeonato (1) → partida (N)` por `partida.campeonato_id`.
- **N:N** `equipe ↔ campeonato` por `equipe_campeonato`.
- **N:N** `jogador ↔ partida` por `jogador_partida`.

Há ainda `tecnico.equipe_id` (1:N) e referências às equipes mandante e visitante em partidas.

## Orientação a objetos

- **Abstração:** classe abstrata `Pessoa`.
- **Encapsulamento:** atributos privados, acessados por getters e setters.
- **Herança:** `Jogador` e `Tecnico` estendem `Pessoa`.
- **Polimorfismo:** `getPapel()` é abstrato em `Pessoa` e sobrescrito nas duas subclasses.
- **Separação de responsabilidades:** `model` (objetos), `database` (estrutura e conexão H2), `dao` (SQL/JDBC), `service` (validação), `controller` (HTTP/JSON).

> Observação: o CRUD HTTP utiliza mapas de dados e um controlador genérico para reduzir repetição. As classes de domínio demonstram os pilares OO, mas não são diretamente utilizadas pelo controlador. Esta é uma simplificação didática que pode ser aprimorada.

## Pré-requisitos

- OpenJDK **21 ou superior** (`java -version`)
- Apache Maven (`mvn -version`)

## Compilar e executar

Abra o terminal na pasta que contém `pom.xml`:

```powershell
mvn clean package
java -jar target/api-campeonatos-esportivos-1.0.0.jar
```

A API estará em `http://localhost:8080`. Para interromper, `Ctrl+C`.

Na primeira execução, a pasta `data/` será criada com os arquivos do H2. O banco **não é in-memory**. Reiniciar o servidor não apaga os dados. A pasta `data/` é ignorada pelo Git.

## Endpoints CRUD

| Recurso | GET lista | GET por ID | POST | PUT por ID | DELETE por ID |
|---|---|---|---|---|---|
| Equipes | `/equipes` | `/equipes/1` | `/equipes` | `/equipes/1` | `/equipes/1` |
| Jogadores | `/jogadores` | `/jogadores/1` | `/jogadores` | `/jogadores/1` | `/jogadores/1` |
| Técnicos | `/tecnicos` | `/tecnicos/1` | `/tecnicos` | `/tecnicos/1` | `/tecnicos/1` |
| Campeonatos | `/campeonatos` | `/campeonatos/1` | `/campeonatos` | `/campeonatos/1` | `/campeonatos/1` |
| Partidas | `/partidas` | `/partidas/1` | `/partidas` | `/partidas/1` | `/partidas/1` |

`PUT` substitui os campos editáveis: envie os obrigatórios e os demais que quiser manter. IDs são gerados automaticamente.

### Relacionamentos N:N

- `GET /inscricoes` — lista equipes inscritas nos campeonatos.
- `POST /inscricoes` — JSON `{ "equipe_id": 1, "campeonato_id": 1 }`.
- `DELETE /inscricoes/1/1` — remove inscrição da equipe 1 no campeonato 1.
- `GET /participacoes` — lista jogadores participantes de partidas.
- `POST /participacoes` — JSON `{ "jogador_id": 1, "partida_id": 1 }`.
- `DELETE /participacoes/1/1` — remove jogador 1 da partida 1.

Os IDs devem existir nas tabelas de origem. Não é possível excluir registros referenciados por outros sem remover primeiro as dependências.

## Exemplo de teste no PowerShell

Abra **outro terminal**, mantendo a API em execução:

```powershell
$equipe = Invoke-RestMethod -Method Post -Uri http://localhost:8080/equipes -ContentType 'application/json' -Body '{"nome":"Águias","cidade":"São José dos Campos"}'
$campeonato = Invoke-RestMethod -Method Post -Uri http://localhost:8080/campeonatos -ContentType 'application/json' -Body '{"nome":"Copa Regional","modalidade":"Basquete"}'
$jogador = Invoke-RestMethod -Method Post -Uri http://localhost:8080/jogadores -ContentType 'application/json' -Body ("{`"nome`":`"Carlos`",`"equipe_id`":" + $equipe.id + ",`"numero`":23}")
Invoke-RestMethod -Method Post -Uri http://localhost:8080/inscricoes -ContentType 'application/json' -Body ("{`"equipe_id`":" + $equipe.id + ",`"campeonato_id`":" + $campeonato.id + "}")
Invoke-RestMethod http://localhost:8080/equipes
Invoke-RestMethod http://localhost:8080/inscricoes
```

Para testar a outra relação N:N, crie uma partida com `campeonato_id` existente e depois faça `POST /participacoes` com IDs do jogador e da partida.

## HTTP e erros

- `200`: leitura, atualização ou exclusão realizada.
- `201`: criação realizada.
- `400`: JSON, ID ou campos inválidos.
- `404`: recurso ou registro não encontrado.
- `405`: método não permitido na rota.
- `409`: violação de integridade referencial ou associação duplicada.
- `500`: falha interna.

## Estrutura

```text
src/main/java/br/edu/lp2/
  App.java
  controller/ApiController.java
  dao/CrudDAO.java
  database/Database.java
  model/Pessoa.java, Jogador.java, Tecnico.java, Equipe.java, Campeonato.java, Partida.java
  service/CrudService.java
```

## Publicação

Crie um repositório **GitHub ou GitLab**, publique o código-fonte, o `pom.xml` e este README. Não publique `data/` nem `target/`. A entrega no Moodle é a **URL do repositório**, conforme o enunciado.
