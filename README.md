# PetFera

[![CI](https://github.com/pvictor728/petfera/actions/workflows/ci.yml/badge.svg)](https://github.com/pvictor728/petfera/actions/workflows/ci.yml)

API de um petshop que cuida de animais domésticos, exóticos e nativos. Projeto pessoal, evolução do
[pet-fera](https://github.com/pvictor728/pet-fera), trabalho em C++ da disciplina de Linguagem de Programação I da
UFRN, feito com Herbet Pessoa da Silva Filho.

Java 21, Spring Boot, PostgreSQL, Flyway e Docker.

## Regras

- Todo animal tem um veterinário e um tratador.
- O tratador tem um nível: verde, azul ou vermelho. Anfíbios e aves pedem verde, mamíferos e répteis pedem azul, e
  animais perigosos pedem vermelho. Um nível maior atende os menores.
- Animal nativo só é cadastrado com permissão do Ibama.
- Quem ainda cuida de animais não pode ser removido.

## Como rodar

Requer Docker. Copie `.env.example` para `.env`, preencha a senha e rode:

```
docker compose up -d --build
```

- API: http://localhost:8081/animais
- Documentação: http://localhost:8081/swagger-ui.html

Com `DEMO=true`, um banco vazio recebe 16 animais de espécies reais e uma equipe fictícia. As categorias de risco de
extinção são as da avaliação mundial da [IUCN](https://www.iucnredlist.org).

Para parar: `docker compose stop`. Os dados são mantidos.

## Testes

Requer JDK 21 e Docker. Na pasta `api`:

```
./mvnw verify
```
