# DnDCharacter

API REST para gerenciar fichas de personagens de D&D 5ª edição. O projeto permite cadastrar usuários, criar fichas, definir classes customizadas com bônus de atributos e administrar itens e inventários.

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de usuários
- Login com validação de e-mail e senha
- Autenticação stateless por JWT e permissões `ROLE_USER` / `ROLE_ADMIN`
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
- Spring Security
- JWT (Auth0 Java JWT)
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

### Autenticação e autorização

O cadastro público cria contas com a permissão `ROLE_USER`; a senha é persistida com BCrypt. Para entrar, use `POST /dnd-character/api/auth/login` (o endereço legado `/dnd-character/api/users/login` também é aceito). O token retornado deve ser enviado nas rotas protegidas:

```http
Authorization: Bearer <TOKEN>
```

Cadastro e login são públicos. A documentação Swagger/OpenAPI também é pública. Todas as demais rotas exigem JWT válido. As listagens globais e as operações de gerenciamento de usuários exigem `ROLE_ADMIN`; rotas de recursos individuais verificam também se o recurso pertence ao usuário autenticado. Para promover uma conta a administradora, faça isso por um procedimento administrativo confiável no banco (por exemplo, `UPDATE users SET role = 'ROLE_ADMIN' WHERE email = 'admin@example.com'`); nunca aceite a role enviada no cadastro.

Exemplo de login:

```http
POST /dnd-character/api/auth/login
Content-Type: application/json

{"email":"aria@example.com","password":"senha-de-teste"}
```

A resposta contém `token`, `tokenType` (`Bearer`) e `expiresIn` em segundos. Credenciais inválidas retornam `401`; token ausente em recurso protegido retorna `401`; usuário autenticado sem permissão retorna `403`.

Configure as variáveis de ambiente antes de iniciar a aplicação:

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `JWT_SECRET` | Sim | — | Segredo aleatório com no mínimo 32 bytes para HMAC256; não o armazene no repositório. |
| `JWT_ISSUER` | Não | `dnd-character-api` | Emissor validado nos tokens. |
| `JWT_EXPIRATION_SECONDS` | Não | `3600` | Validade do token em segundos. |

O arquivo `.env.example` lista as variáveis, mas Spring Boot não carrega arquivos `.env` automaticamente. No Windows, uma variável de ambiente criada depois que a IDE foi iniciada não aparece nos processos filhos daquela IDE. Para executar pelo PowerShell usando a variável persistida no ambiente do usuário:

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable('JWT_SECRET', 'User')
.\mvnw.cmd spring-boot:run
```

Para executar pelo botão da IDE, feche todos os processos da IDE e abra-a novamente após configurar as variáveis; alternativamente, configure `JWT_SECRET` nas variáveis de ambiente da configuração de execução. Em Linux/macOS, use `export` antes de iniciar a IDE ou a aplicação. Gere um valor aleatório forte para `JWT_SECRET`; a aplicação falha na inicialização com uma mensagem explícita se a variável estiver ausente ou tiver menos de 32 bytes.

### Usuários

```http
POST   /dnd-character/api/users
```

O cadastro retorna apenas identificador, nome, e-mail, role, estado e data de criação. Senhas nunca são incluídas nas respostas. Os endpoints `GET`, `PUT` e `DELETE /api/users/{id}` e `GET /api/users` são exclusivos de administradores.

Exemplo de cadastro público:

```json
{
  "name": "Aria Silva",
  "email": "aria@example.com",
  "password": "senha-de-teste"
}
```

As migrations adicionam a role `ROLE_USER` às contas existentes e convertem as senhas legadas em hashes BCrypt, preservando as credenciais atuais.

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

Todos os endpoints de personagens, classes, itens e inventário requerem autenticação e devem receber o cabeçalho `Authorization: Bearer <TOKEN>`.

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
