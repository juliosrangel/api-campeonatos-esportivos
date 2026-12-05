# Roteiro para apresentação individual

## 1. Contexto

API REST para gerenciamento de equipes, jogadores, técnicos, campeonatos e partidas esportivas.

## 2. Tecnologias

Java 21, HttpServer do JDK, JDBC, H2 persistente em arquivo, Jackson e Maven.

A aplicação não utiliza frameworks como Spring Boot.

## 3. Relacionamentos 1:N

- Uma equipe possui vários jogadores.
- Um campeonato possui várias partidas.

Os relacionamentos são implementados por meio de chaves estrangeiras.

## 4. Relacionamentos N:N

- Equipes participam de vários campeonatos.
- Jogadores participam de várias partidas.

Os relacionamentos são implementados por meio das tabelas intermediárias `equipe_campeonato` e `jogador_partida`.

## 5. Orientação a objetos

- Abstração: classe abstrata `Pessoa` e interface `RequisicaoHandler`.
- Encapsulamento: atributos privados e métodos de acesso.
- Herança: classes `Jogador` e `Tecnico` estendem `Pessoa`.
- Polimorfismo: implementações diferentes da interface `RequisicaoHandler` executadas em tempo de execução.

## 6. Arquitetura

O Controller recebe a requisição HTTP, identifica o recurso solicitado e seleciona o Handler adequado.

O Handler processa a operação, utiliza o Service para validação quando necessário e acessa o DAO para realizar a persistência.

O Database é responsável pela conexão e estrutura do banco H2.

Fluxo simplificado:

    Requisição HTTP
          |
          v
    ApiController
          |
          v
    RequisicaoHandler
          |
          v
    Handler específico
          |
          v
    CrudService / CrudDAO
          |
          v
    Banco H2

## 7. Handlers e responsabilidades

- GetHandler: consultas.
- PostHandler: criação de registros.
- PutHandler: atualização de registros.
- DeleteHandler: exclusão de registros.
- AssociacaoHandler: gerenciamento dos relacionamentos N:N.
- HttpUtil: operações auxiliares de HTTP e JSON.

Todos os Handlers de requisição implementam a interface `RequisicaoHandler`.

## 8. Demonstração do polimorfismo

Apresentar a interface `RequisicaoHandler` e suas implementações.

Mostrar no `ApiController` a seleção do Handler e a chamada:

    handler.handle(exchange, definicao, partes);

A variável é do tipo `RequisicaoHandler`, mas o comportamento executado depende da implementação selecionada em tempo de execução.

Por exemplo:

- GET executa o comportamento do GetHandler.
- POST executa o comportamento do PostHandler.
- PUT executa o comportamento do PutHandler.
- DELETE executa o comportamento do DeleteHandler.

O polimorfismo está presente no fluxo real da aplicação.

## 9. Demonstração prática

1. Compilar o projeto com Maven.
2. Iniciar a API.
3. Criar uma equipe.
4. Consultar a equipe.
5. Atualizar a equipe.
6. Excluir a equipe.
7. Criar registros e demonstrar as associações N:N.
8. Consultar e excluir as associações.
9. Demonstrar a validação de campos obrigatórios.
10. Reiniciar a aplicação e verificar a persistência dos registros.

## 10. Melhorias realizadas após a apresentação inicial

- Aplicação efetiva de polimorfismo no processamento das requisições.
- Refatoração do Controller.
- Criação de Handlers com responsabilidades específicas.
- Centralização das operações auxiliares de HTTP e JSON.
- Redução da concentração de responsabilidades no Controller.
- Preservação das operações CRUD e dos relacionamentos existentes.

## 11. Decisões de implementação

O CRUD utiliza mapas de dados e definições genéricas de entidades para reduzir a duplicação de código.

Jogador e Tecnico são utilizados na criação e atualização pelo método preencherEntidade do CrudDAO. As consultas continuam retornando mapas. Além disso, o polimorfismo é aplicado efetivamente por meio dos Handlers no processamento das requisições HTTP.

A refatoração mantém a estrutura do banco de dados e as funcionalidades existentes.