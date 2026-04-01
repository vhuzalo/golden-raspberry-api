# Golden Raspberry API

API Java Spring Boot para cálculo de intervalos de prêmio Golden Raspberry por produtor a partir de um CSV carregado na pasta resources do projeto.

##  Pré-requisitos

- Java 17+
- Maven 3.8+

##  Como rodar

1. Abra terminal na raiz do projeto (`d:\git\golden-raspberry-api`).
2. Rode:

```bash
mvn clean spring-boot:run
```

ou para testar:

```bash
mvn test
```

### Opção de CSV externo

Você pode passar caminho de CSV externo para facilitar testes com outros arquivos:

```bash
mvn spring-boot:run -D"spring-boot.run.arguments=--csv-path=file:///C:/temp/Movielist.csv"
```

ou ao executar o JAR:

```bash
java -jar target/golden-raspberry-api-0.0.1-SNAPSHOT.jar --csv-path=file:///C:/temp/Movielist.csv
```

##  Endpoints

Base: `http://localhost:8080/api/producers/intervals

- `GET /api/producers/intervals` - retorna o JSON com os produtores de menor e maior intervalo entre prêmios.

##  Swagger (Documentação OpenAPI)

- `http://localhost:8080/swagger-ui.html`

##  Monitor do banco (H2 Console)

- `http://localhost:8080/h2-console`

Configuração de conexão (H2 em memória):
- JDBC URL: `jdbc:h2:mem:goldenraspberry`
- Driver: `org.h2.Driver`
- Usuário: `sa`
- Senha: (vazio)

> Atenção: o banco é em memória (`create-drop`), dados não persistem após parada da aplicação.

## 🧩 Dados de origem

- Arquivo CSV importado automaticamente em startup:
  - `src/main/resources/Movielist.csv`

## 🧪 Testes

- Teste de integração principal:
  - `ProducerAwardControllerIntegrationTest`

Execute:

```bash
mvn test
```

## ⚙️ Observações

- Configurações principais em `src/main/resources/application.yaml`.
- Auto-escaneamento: pacote principal `com.vagnerhuzalo.goldenraspberry.api`.
