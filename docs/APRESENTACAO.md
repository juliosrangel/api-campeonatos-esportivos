# Roteiro para apresentação individual

1. **Contexto:** API REST para equipes, jogadores, campeonatos e partidas.
2. **Tecnologias:** Java 21, HttpServer do JDK, JDBC, H2 em arquivo, Jackson, Maven.
3. **1:N:** uma equipe tem vários jogadores; um campeonato tem várias partidas.
4. **N:N:** equipes participam de campeonatos e jogadores participam de partidas, via tabelas intermediárias.
5. **OO:** `Pessoa` abstrata, atributos privados, `Jogador`/`Tecnico` herdando, `getPapel()` sobrescrito.
6. **Arquitetura:** Controller recebe HTTP; Service valida; DAO executa SQL; Database cria as tabelas.
7. **Demonstração:** iniciar JAR, criar equipe, campeonato, jogador, partida; inscrever equipe; registrar participação; listar e reiniciar para comprovar persistência.
8. **Limitação consciente:** controlador CRUD genérico usa mapas; classes do domínio representam os conceitos OO, mas ainda não são usadas no fluxo de persistência.

Prepare-se para explicar por que existem chaves estrangeiras e tabelas intermediárias e como o H2 mantém dados após reiniciar.
