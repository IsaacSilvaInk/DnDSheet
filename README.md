# DnDCharacter

API REST para gerenciar fichas de personagens de D&D 5ª edição. O projeto permite cadastrar usuários, criar fichas, definir classes customizadas com bônus de atributos e administrar itens e inventários.

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de usuários
- Login com validação de e-mail e senha
- Cadastro e consulta de personagens
- Associação de personagens e classes ao usuário proprietário
- Classes customizadas com bônus para Força, Destreza, Constituição, Inteligência, Sabedoria e Carisma
- Cálculo dos atributos efetivos somando o bônus da classe ao valor base
- Cadastro de itens customizados
- Gerenciamento de quantidade e estado equipado dos itens no inventário
- Migrations automáticas do banco com Flyway
- Documentação interativa da API com Swagger/OpenAPI

## Tecnologias

- Java 17
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA
- PostgreSQL
- Flyway
- SpringDoc OpenAPI
- Maven
- Lombok

## Pré-requisitos

- JDK 17 ou superior
- PostgreSQL 12 ou superior
- Maven 3.9 ou o wrapper Maven incluído no projeto

## Configuração do banco

Crie um banco chamado `dndcharacter`:

```sql
CREATE DATABASE dndcharacter;
```

Configure a URL, o usuário e a senha do PostgreSQL em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dndcharacter
spring.datasource.username=postgres
spring.datasource.password=SUA_SENHA
```

O Flyway executará automaticamente as migrations presentes em `src/main/resources/db/migration` na primeira inicialização.

## Executando o projeto

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw spring-boot:run
```

Também é possível executar com Maven instalado:

```bash
mvn spring-boot:run
```

A aplicação estará disponível em:

```text
http://localhost:8080/dnd-character
```

## Documentação da API

Com a aplicação em execução, acesse:

```text
http://localhost:8080/dnd-character/swagger-ui/index.html
```

## Principais endpoints

Todos os endpoints são prefixados por `/dnd-character`.

| Recurso | Base da rota | Operações |
|---|---|---|
| Usuários | `/api/users` | Cadastro, consulta, atualização, exclusão e login |
| Personagens | `/api/characters` | Cadastro, consulta, atualização e exclusão |
| Classes | `/api/classes` | Cadastro, consulta, atualização e exclusão |
| Itens | `/api/items` | Cadastro, consulta, atualização e exclusão |
| Inventário | `/api/characters/{characterId}/items` | Adicionar, listar, atualizar e remover itens |

### Usuários

```http
GET    /dnd-character/api/users
GET    /dnd-character/api/users/{id}
POST   /dnd-character/api/users
PUT    /dnd-character/api/users/{id}
DELETE /dnd-character/api/users/{id}
POST   /dnd-character/api/users/login
```

Exemplo de cadastro:

```json
{
  "name": "Aria Silva",
  "email": "aria@example.com",
  "password": "senha-de-teste"
}
```

Exemplo de login:

```json
{
  "email": "aria@example.com",
  "password": "senha-de-teste"
}
```

### Personagens

```http
GET    /dnd-character/api/characters
GET    /dnd-character/api/characters/{id}
GET    /dnd-character/api/characters/user/{userId}
POST   /dnd-character/api/characters?userId={userId}&classId={classId}
PUT    /dnd-character/api/characters/{id}?userId={userId}&classId={classId}
DELETE /dnd-character/api/characters/{id}
```

Exemplo de ficha:

```json
{
  "name": "Aria Ventobravo",
  "race": "Elfa",
  "level": 1,
  "background": "Acólita",
  "alignment": "Neutra e Boa",
  "experiencePoints": 0,
  "strength": 14,
  "dexterity": 12,
  "constitution": 13,
  "intelligence": 10,
  "wisdom": 15,
  "charisma": 11,
  "armorClass": 15,
  "initiative": 2,
  "speed": 30,
  "maxHitPoints": 12,
  "currentHitPoints": 12,
  "temporaryHitPoints": 0,
  "hitDice": "1d10"
}
```

### Classes

```http
GET    /dnd-character/api/classes
GET    /dnd-character/api/classes/{id}
GET    /dnd-character/api/classes/user/{userId}
POST   /dnd-character/api/classes?userId={userId}
PUT    /dnd-character/api/classes/{id}?userId={userId}
DELETE /dnd-character/api/classes/{id}
```

Exemplo de classe:

```json
{
  "name": "Guardião Arcano",
  "description": "Uma classe customizada voltada ao combate mágico.",
  "hitDie": "d10",
  "bonuses": [
    {
      "attribute": "strength",
      "bonus": 2
    },
    {
      "attribute": "wisdom",
      "bonus": 1
    }
  ]
}
```

Os atributos aceitos são `strength`, `dexterity`, `constitution`, `intelligence`, `wisdom` e `charisma`.

### Itens

```http
GET    /dnd-character/api/items
GET    /dnd-character/api/items/{id}
GET    /dnd-character/api/items/user/{userId}
POST   /dnd-character/api/items?userId={userId}
PUT    /dnd-character/api/items/{id}?userId={userId}
DELETE /dnd-character/api/items/{id}
```

Exemplo de item:

```json
{
  "name": "Espada longa",
  "description": "Uma lâmina equilibrada para combate.",
  "itemType": "Arma",
  "rarity": "Comum",
  "weight": 3.00,
  "cost": "15 po"
}
```

### Inventário

```http
GET    /dnd-character/api/characters/{characterId}/items
POST   /dnd-character/api/characters/{characterId}/items
PUT    /dnd-character/api/characters/{characterId}/items/{itemId}
DELETE /dnd-character/api/characters/{characterId}/items/{itemId}
```

Exemplo de associação:

```json
{
  "itemId": 12,
  "quantity": 1,
  "equipped": true
}
```

O item precisa pertencer ao mesmo usuário proprietário do personagem.

## Testes

Execute a suíte do projeto com:

```bash
.\mvnw.cmd test
```

Ou, em sistemas Unix:

```bash
./mvnw test
```

## Estrutura principal

```text
src/main/java/br/csi/DnDCharacter
├── controller/     Rotas REST e documentação OpenAPI
├── dto/            Objetos de requisição
├── model/          Entidades JPA
├── repository/     Repositórios Spring Data
└── service/        Regras de negócio

src/main/resources
├── application.properties
└── db/migration/   Migrations Flyway
```
