# MS-AV-03 — Microsserviços com Kafka

Sistema de gerenciamento de chamados de uma operadora de internet, em
arquitetura de microsserviços com Spring Boot, Apache Kafka, H2 e
Spring Cloud Config Server.

O `ticket-service` recebe o chamado, grava no seu próprio banco e faz a
**triagem**: chamados `TECNICO` vão para a fila `chamado-tecnico` e chamados
`FINANCEIRO` vão para a fila `chamado-financeiro`. Cada fila é consumida por um
microsserviço independente, que grava o chamado na sua própria base.

```
                        POST /api/chamados
                               │
                               ▼
                    ┌─────────────────────┐
                    │   ticket-service    │  :8081   H2 ticketdb
                    │  (triagem/produtor) │          (chamados + histórico)
                    └──────────┬──────────┘
              categoria        │        categoria
              TECNICO          │        FINANCEIRO
          ┌────────────────────┴────────────────────┐
          ▼                                         ▼
  [ chamado-tecnico ]        KAFKA         [ chamado-financeiro ]
          │                                         │
          ▼                                         ▼
┌─────────────────────┐                 ┌─────────────────────┐
│  technical-service  │ :8082           │  financial-service  │ :8083
│    (consumidor)     │ H2 technicaldb  │    (consumidor)     │ H2 financialdb
└─────────────────────┘                 └─────────────────────┘

        config-server :8888 → porta, Kafka e H2 de todos os serviços
```

## Microsserviços

| Pasta | Serviço | Porta | Papel |
|---|---|---|---|
| `config-server` | MS 4 — Spring Cloud Config Server | 8888 | Centraliza as configurações dos demais |
| `ticket-service` | MS 1 — Atendimento e Triagem | 8081 | Recebe o chamado, grava e publica na fila |
| `technical-service` | MS 2 — Atendimento Técnico | 8082 | Consome `chamado-tecnico` |
| `financial-service` | MS 3 — Atendimento Financeiro | 8083 | Consome `chamado-financeiro` |

## Como executar

Ordem: **Kafka → config-server → demais serviços** (os serviços buscam porta,
Kafka e H2 no config-server ao iniciar).

1. Subir o Kafka (no diretório `bin\windows` do Kafka):
   ```
   kafka-storage.bat random-uuid
   kafka-storage.bat format --standalone -t [ID GERADO ACIMA] -c ..\config\server.properties
   kafka-server-start.bat ..\config\server.properties
   ```
   Os tópicos `chamado-tecnico` e `chamado-financeiro` são criados
   automaticamente pelo `ticket-service` (classe `KafkaConfig`).

2. Subir o config-server:
   ```
   cd config-server
   mvnw spring-boot:run
   ```

3. Subir os três serviços, cada um em um terminal:
   ```
   cd ticket-service
   mvnw spring-boot:run
   ```
   ```
   cd technical-service
   mvnw spring-boot:run
   ```
   ```
   cd financial-service
   mvnw spring-boot:run
   ```

## MS 4 — config-server

As configurações ficam em
`config-server/src/main/resources/config-repo/` (perfil `native` do Spring
Cloud Config, para funcionar sem precisar criar um repositório git local):

| Arquivo | Conteúdo |
|---|---|
| `application.properties` | Compartilhado: `spring.kafka.bootstrap-servers`, nomes dos tópicos, console H2 e JPA |
| `ticket-service.properties` | `server.port=8081`, banco `ticketdb`, serializers do **produtor** |
| `technical-service.properties` | `server.port=8082`, banco `technicaldb`, `group-id` e deserializers do **consumidor** |
| `financial-service.properties` | `server.port=8083`, banco `financialdb`, `group-id` e deserializers do **consumidor** |

Cada serviço tem no seu `application.properties` apenas o nome e o endereço do
config-server:

```properties
spring.application.name=ticket-service
spring.config.import=configserver:http://localhost:8888
```

Para conferir o que o config-server entrega:

- `http://localhost:8888/ticket-service/default`
- `http://localhost:8888/technical-service/default`
- `http://localhost:8888/financial-service/default`

## MS 1 — ticket-service (`:8081`)

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/chamados` | Abrir chamado (grava e encaminha para a fila da categoria) |
| GET | `/api/chamados/{id}` | Consultar chamado |
| GET | `/api/chamados` | Listar chamados |
| GET | `/api/chamados/{id}/historico` | Consultar histórico |
| PUT | `/api/chamados/{id}/fechar` | *(extra)* Fechar chamado — status `FECHADO` |

Definição do chamado: `id`, `nomeCliente`, `email`, `telefone`, `categoria`
(`TECNICO`/`FINANCEIRO`), `descricao`, `status` (`ABERTO`/`FECHADO`) e
`dataAbertura`. O `id`, o `status` (`ABERTO`) e a `dataAbertura` são definidos
pelo serviço.

Para a fila vão somente **id**, **nome do cliente** e **descrição**, em JSON:

```json
{"id": 1, "nomeCliente": "Maria Souza", "descricao": "Internet caindo varias vezes ao dia"}
```

O **histórico** registra cada evento do chamado em ordem cronológica:

| Evento | Quando |
|---|---|
| `ABERTO` | Chamado gravado no banco |
| `ENCAMINHADO` | Kafka confirmou o recebimento na fila (informa qual fila) |
| `FALHA_ENCAMINHAMENTO` | Erro ao publicar no Kafka |
| `FECHADO` | Chamado fechado pelo endpoint extra |

## MS 2 — technical-service (`:8082`)

| Método | Rota | Descrição |
|---|---|---|
| PUT | `/api/chamados/tecnico/{id}` | Atualizar os dados do chamado |
| GET | `/api/chamados/tecnico/{id}` | Consultar chamado técnico |
| GET | `/api/chamados/tecnico` | Listar chamados técnicos |

Ao chegar uma mensagem em `chamado-tecnico`, o serviço grava o chamado só com
`id`, `nomeCliente` e `descricao`. Os demais campos — `tipoConexao`
(`FIBRA`/`RADIO`/`CABO`), `velocidadeContratada`, `velocidadeInformada`,
`possuiSinal`, `enderecoInstalacao` e `necessitaVisita` — são preenchidos
depois pelo PUT. O encaminhamento para a equipe técnica é simulado por log.

## MS 3 — financial-service (`:8083`)

| Método | Rota | Descrição |
|---|---|---|
| PUT | `/api/chamados/financeiro/{id}` | Atualizar os dados do chamado |
| GET | `/api/chamados/financeiro/{id}` | Consultar chamado financeiro |
| GET | `/api/chamados/financeiro` | Listar chamados financeiros |

Ao chegar uma mensagem em `chamado-financeiro`, o serviço grava `id`,
`nomeCliente` e `descricao`. Os dados da fatura — `numeroFatura`,
`valorFatura`, `dataVencimento`, `dataPagamento` (formato `aaaa-mm-dd`) e
`formaPagamento` (`PIX`/`BOLETO`/`CARTAO`) — são preenchidos pelo PUT.

Nos dois PUTs, campos não enviados mantêm o valor atual, e o `id`, o
`nomeCliente` e a `descricao` (que vieram da fila) não são alterados.

## Testando o fluxo

1. Abrir um chamado técnico e um financeiro:
   ```
   curl -X POST http://localhost:8081/api/chamados -H "Content-Type: application/json" -d "{\"nomeCliente\":\"Maria Souza\",\"email\":\"maria@email.com\",\"telefone\":\"(11) 99999-0000\",\"categoria\":\"TECNICO\",\"descricao\":\"Internet caindo varias vezes ao dia\"}"

   curl -X POST http://localhost:8081/api/chamados -H "Content-Type: application/json" -d "{\"nomeCliente\":\"Joao Lima\",\"email\":\"joao@email.com\",\"telefone\":\"(11) 98888-0000\",\"categoria\":\"FINANCEIRO\",\"descricao\":\"Pagamento por PIX nao reconhecido\"}"
   ```
2. Ver o histórico (deve ter `ABERTO` e `ENCAMINHADO`):
   ```
   curl http://localhost:8081/api/chamados/1/historico
   ```
3. Conferir que cada chamado chegou no serviço certo:
   ```
   curl http://localhost:8082/api/chamados/tecnico
   curl http://localhost:8083/api/chamados/financeiro
   ```
4. Completar os dados:
   ```
   curl -X PUT http://localhost:8082/api/chamados/tecnico/1 -H "Content-Type: application/json" -d "{\"tipoConexao\":\"FIBRA\",\"velocidadeContratada\":500,\"velocidadeInformada\":50,\"possuiSinal\":true,\"enderecoInstalacao\":\"Rua Guaipa, 678 - Sao Paulo/SP\",\"necessitaVisita\":true}"

   curl -X PUT http://localhost:8083/api/chamados/financeiro/2 -H "Content-Type: application/json" -d "{\"numeroFatura\":\"FAT-2026-11-000123\",\"valorFatura\":129.90,\"dataVencimento\":\"2026-11-10\",\"dataPagamento\":\"2026-11-09\",\"formaPagamento\":\"PIX\"}"
   ```

Também dá para acompanhar as mensagens direto no Kafka:

```
kafka-console-consumer.bat --topic chamado-tecnico --from-beginning --bootstrap-server localhost:9092
```

## Swagger e H2

| Serviço | Swagger UI | Console H2 | JDBC URL | Usuário / senha |
|---|---|---|---|---|
| ticket-service | `http://localhost:8081/swagger-ui/index.html` | `http://localhost:8081/h2-console` | `jdbc:h2:file:./data/ticketdb` | `sa` / `ticket` |
| technical-service | `http://localhost:8082/swagger-ui/index.html` | `http://localhost:8082/h2-console` | `jdbc:h2:file:./data/technicaldb` | `sa` / `tecnico` |
| financial-service | `http://localhost:8083/swagger-ui/index.html` | `http://localhost:8083/h2-console` | `jdbc:h2:file:./data/financialdb` | `sa` / `financeiro` |

As bases H2 são gravadas em arquivo (pasta `data/` de cada serviço), então os
dados continuam lá depois de reiniciar. Isso combina com o Kafka: o grupo de
consumidores guarda até onde já leu, então um banco em memória perderia os
chamados já consumidos a cada reinício.

## Estrutura

```
config-server/
└── src/main/resources/
    ├── application.properties                # porta 8888 + perfil native
    └── config-repo/                          # configuracoes servidas
        ├── application.properties            # compartilhado (Kafka, topicos, H2)
        ├── ticket-service.properties
        ├── technical-service.properties
        └── financial-service.properties

ticket-service/src/main/java/aula/microservicos/ticket/
├── TicketServiceApplication.java
├── GerenciamentoException.java              # validacao -> HTTP 400
├── chamado/
│   ├── ChamadoController.java                # endpoints do MS 1
│   ├── ChamadoService.java                   # grava, encaminha e registra historico
│   ├── Chamado.java / ChamadoRequest.java / HistoricoChamado.java
│   ├── Categoria.java / StatusChamado.java
│   └── ChamadoRepository.java / HistoricoRepository.java
└── kafka/
    ├── KafkaConfig.java                      # cria os dois topicos
    ├── ChamadoProducer.java                  # triagem: categoria -> fila
    └── ChamadoMensagem.java                  # {id, nomeCliente, descricao}

technical-service/src/main/java/aula/microservicos/technical/
├── chamado/   ChamadoTecnico, TipoConexao, AtualizacaoTecnicaRequest, controller, repository
└── kafka/     ChamadoTecnicoConsumer (@KafkaListener chamado-tecnico), ChamadoMensagem

financial-service/src/main/java/aula/microservicos/financial/
├── chamado/   ChamadoFinanceiro, FormaPagamento, AtualizacaoFinanceiraRequest, controller, repository
└── kafka/     ChamadoFinanceiroConsumer (@KafkaListener chamado-financeiro), ChamadoMensagem
```
