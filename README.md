# catalog-api

API de catálogo usando Java 21, Spring Boot 3.3.x e PostgreSQL.

## Como rodar localmente

Pré-requisitos: Java 21, Maven e um PostgreSQL acessível.

```bash
mvn spring-boot:run
```

Defina as variáveis de ambiente antes de rodar:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://<host>:5432/<db>"
export SPRING_DATASOURCE_USERNAME="<user>"
export SPRING_DATASOURCE_PASSWORD="<pass>"
```

## Como rodar testes

```bash
mvn clean verify
```

Ao final, o JaCoCo gera o relatório em `target/site/jacoco/index.html`.

## Swagger

Acesse `http://localhost:8080/swagger-ui.html` após subir a aplicação.

## Endpoints principais

- Categories: `POST /categories`, `GET /categories`, `GET /categories/{id}`, `PUT /categories/{id}`, `DELETE /categories/{id}`
- Products: `POST /products`, `GET /products?categoryId=&page=&size=`, `GET /products/{id}`, `PUT /products/{id}`, `DELETE /products/{id}`
- Extra: `GET /categories/{id}/products`

## CI/CD no Azure DevOps

Pipeline em `azure-pipelines.yml` com:
- Build e testes (Java 21) usando Maven `clean verify`
- Publicação do artefato JAR
- Deploy no Azure App Service (`catalog-api-cp5`) via `AzureWebApp@1`

Configure o Service Connection `SERVICE-CONN-NOME` no projeto do Azure DevOps e garanta a variável `runtimeStack` como `JAVA|21-java21`.

## Checklist do checkpoint

- Task criada para implementação
- Pull Request aberto com políticas ativas (review, build)
- CI/CD configurado (pipeline YAML)
- CRUD completo de Category e Product
- Vídeo de demonstração com execução local, testes e Swagger

## Variáveis de ambiente

- `SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<db>`
- `SPRING_DATASOURCE_USERNAME=<user>`
- `SPRING_DATASOURCE_PASSWORD=<pass>`

## Banco de Dados (provisionamento)

- Local: os comandos para criar banco/usuário e permissões estão em `db/provisioning.sql`.
- Nuvem (Azure PostgreSQL Flexible Server): executar `db/provisioning.sql` com um usuário admin e usar URL com `?sslmode=require`.
