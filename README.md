# Sistema de Processamento de Pedidos — Microsserviços

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-brightgreen?logo=springboot)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-orange?logo=rabbitmq)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)

Projeto backend demonstrando arquitetura de microsserviços com mensageria assíncrona utilizando Java, Spring Boot, RabbitMQ e Docker.

---

## Arquitetura

```
┌─────────────────┐        ┌─────────────────────────────────────────┐
│  Cliente HTTP   │        │             RabbitMQ Broker              │
│ (curl/Postman)  │        │                                          │
└────────┬────────┘        │  ecommerce.exchange (topic)              │
         │ POST /orders     │                                          │
         ▼                  │  order.created.queue ──► inventory      │
┌─────────────────┐ evento  │  inventory.updated.queue ──► notification│
│  order-service  │────────►│                                          │
│    :8080        │        └─────────────────────────────────────────┘
│  [PostgreSQL]   │                   │                    │
└─────────────────┘                   ▼                    ▼
                           ┌──────────────────┐  ┌──────────────────┐
                           │inventory-service │  │notification-svc  │
                           │    :8081         │  │    :8082         │
                           │  [PostgreSQL]    │  │  (apenas logs)   │
                           └──────────────────┘  └──────────────────┘
```

### Fluxo de Mensagens

1. O cliente envia `POST /api/orders` para o **order-service**
2. O **order-service** salva o pedido com status `PENDING` e publica um `OrderCreatedEvent` no RabbitMQ
3. O **inventory-service** consome o evento, verifica o estoque, atualiza as quantidades e publica um `InventoryUpdatedEvent`
4. O **notification-service** consome o evento e simula o envio de uma notificação por e-mail (exibe no log)

---

## Tecnologias

| Tecnologia | Finalidade |
|---|---|
| Java 17 | Linguagem de programação |
| Spring Boot 3.2 | Framework da aplicação |
| Spring AMQP | Integração com RabbitMQ |
| Spring Data JPA | Acesso ao banco de dados |
| PostgreSQL 16 | Banco de dados relacional |
| RabbitMQ 3.13 | Message broker |
| Docker & Compose | Conteinerização |
| Lombok | Redução de boilerplate |
| Maven | Ferramenta de build |

---

## Serviços

### order-service (porta 8080)
Recebe requisições de criação de pedido via REST, persiste e publica eventos.

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/api/orders` | Criar um novo pedido |
| `GET` | `/api/orders` | Listar todos os pedidos |
| `GET` | `/api/orders/{id}` | Buscar pedido por ID |

### inventory-service (porta 8081)
Consome eventos de pedido e gerencia o estoque dos produtos.

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/products` | Listar todos os produtos |
| `GET` | `/api/products/{id}` | Buscar produto por ID |

### notification-service (porta 8082)
Consome eventos do inventário e simula o envio de notificações por e-mail (visível nos logs do container).

---

## Como Executar

### Pré-requisitos
- [Docker](https://www.docker.com/) e Docker Compose instalados

### Passo a passo

```bash
# 1. Clonar o repositório
git clone https://github.com/tuliopd17/order-processing-system-microservices.git
cd order-processing-system-microservices

# 2. Subir todos os serviços
docker-compose up --build

# 3. Acessar o painel do RabbitMQ
# http://localhost:15672 (usuário: guest / senha: guest)
```

### Testando o Fluxo Completo

```bash
# Criar um pedido (produtos P001 a P005 já vêm pré-carregados)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cliente-42",
    "items": [
      { "productId": "P001", "quantity": 2 },
      { "productId": "P002", "quantity": 1 }
    ]
  }'

# Listar todos os pedidos
curl http://localhost:8080/api/orders

# Verificar se o estoque foi atualizado
curl http://localhost:8081/api/products
```

Após criar o pedido, acompanhe os logs do notification-service:

```bash
docker logs -f notification-service
```

---

## Estrutura do Projeto

```
projeto-microservicos/
├── docker-compose.yml
├── order-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/portfolio/orderservice/
│       ├── config/         # Configuração do RabbitMQ
│       ├── controller/     # Controllers REST
│       ├── dto/            # Objetos de requisição e resposta
│       ├── event/          # Classes de eventos de mensageria
│       ├── model/          # Entidades JPA
│       ├── repository/     # Repositórios Spring Data
│       └── service/        # Regras de negócio
├── inventory-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/portfolio/inventoryservice/
│       ├── config/
│       ├── consumer/       # Consumidores de mensagens RabbitMQ
│       ├── controller/
│       ├── event/
│       ├── messaging/      # Publicadores de mensagens RabbitMQ
│       ├── model/
│       ├── repository/
│       └── service/
└── notification-service/
    ├── Dockerfile
    ├── pom.xml
    └── src/main/java/com/portfolio/notificationservice/
        ├── config/
        ├── consumer/
        ├── event/
        └── service/
```

---

## Conceitos Demonstrados

- **Microsserviços**: cada serviço é implantado de forma independente e possui seu próprio banco de dados
- **Mensageria Assíncrona**: os serviços se comunicam via eventos pelo RabbitMQ, reduzindo o acoplamento
- **Arquitetura Orientada a Eventos**: mudanças de estado disparam eventos consumidos pelos serviços interessados
- **Banco de Dados por Serviço**: cada serviço possui seus dados isolados (`orderdb`, `inventorydb`)
- **Conteinerização**: ambiente completo reproduzível com um único `docker-compose up`
- **API REST**: endpoints HTTP padrão com payload JSON
- **Validação de Dados**: validação de entrada com Bean Validation (`@Valid`)

---

## Possíveis Melhorias

- [ ] Adicionar Spring Cloud Gateway como API Gateway
- [ ] Adicionar Eureka para service discovery
- [ ] Adicionar rastreamento distribuído com Zipkin/Micrometer
- [ ] Implementar Dead Letter Queue (DLQ) para mensagens com falha
- [ ] Adicionar testes unitários e de integração
- [ ] Adicionar documentação Swagger/OpenAPI

---

## Autor

Túlio Dutra

Feito para fins de portfólio.
Sinta-se à vontade para fazer fork, dar uma estrela ou entrar em contato!
