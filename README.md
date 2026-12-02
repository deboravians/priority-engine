# PriorityEngine

Biblioteca Java reutilizável para priorização de objetos com base em critérios e pesos configuráveis.

Projeto desenvolvido para a cadeira de Reuso de Software da Universidade Federal do Ceará (UFC), Campus Quixadá.

## Equipe

- Debora Silva Viana - 557337
- Anaildo do Nascimento Silva - 552836

## Funcionalidades

- Priorização por média ponderada.
- Critérios e pesos personalizáveis.
- Normalização de valores.
- Regras de elegibilidade.
- Detalhamento das pontuações e motivos de exclusão.

## Estrutura do projeto

O projeto utiliza Maven multimódulo e está dividido em:

- `priority-engine-core`: biblioteca de priorização.
- `maintenance-api`: API de priorização de chamados de manutenção.
- `backlog-api`: API de priorização de tarefas de software.

As duas APIs utilizam a mesma biblioteca, demonstrando seu reuso em contextos diferentes.

## Tecnologias

- Java 25
- Spring Boot
- Maven
- JUnit

## Como executar

É necessário possuir o JDK 25 instalado.

Na raiz do projeto, execute:

```bash
./mvnw clean verify
```

No Windows, utilize `.\mvnw.cmd clean verify`.

Para iniciar a API de manutenção:

```bash
java -jar maintenance-api/target/maintenance-api-1.0.0-SNAPSHOT.jar
```

Para iniciar a API de backlog:

```bash
java -jar backlog-api/target/backlog-api-1.0.0-SNAPSHOT.jar
```

## Endpoints

| Método | Endpoint |
|---|---|
| GET | localhost:8081/api/maintenance/examples |
| POST | localhost:8081/api/maintenance/prioritize |
| GET | localhost:8082/api/backlog/examples |
| POST | localhost:8082/api/backlog/prioritize |

Os endpoints GET retornam dados de exemplo que podem ser utilizados no corpo das requisições POST.

## Utilizando a biblioteca

```java
PriorityEngine<Integer> engine = new PriorityEngine<>(
        List.of(new WeightedCriterion<>("value", 1, value -> value))
);

var ranking = engine.rank(List.of(30, 80, 50));
```

O resultado contém os valores ordenados por prioridade, suas pontuações e o detalhamento dos critérios.

A biblioteca pode ser distribuída como um arquivo JAR ou utilizada como dependência Maven.

## Testes

Os testes automatizados podem ser executados com:

```bash
./mvnw test
```

No Windows, utilize `.\mvnw.cmd test`.
