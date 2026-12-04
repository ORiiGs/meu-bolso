# Meu Bolso

Aplicação fullstack para controle de finanças pessoais. O usuário organiza seus gastos e entradas em categorias, define um limite mensal para cada uma e acompanha, mês a mês, quanto entrou, quanto saiu e para onde o dinheiro foi.

Projeto desenvolvido para o Estágio Supervisionado do curso de Sistemas de Informação.

## Funcionalidades

- Cadastro e login de usuários com autenticação JWT
- Senhas armazenadas com criptografia (BCrypt)
- Rotas protegidas no frontend e no backend
- CRUD de categorias, com cor e limite mensal opcional
- CRUD de lançamentos (entradas e saídas) vinculados a uma categoria
- Filtro de lançamentos por mês
- Dashboard mensal com total de entradas, saídas e saldo
- Gráfico de gastos por categoria
- Aviso quando uma categoria passa do limite mensal
- Últimos lançamentos do mês
- Perfil do usuário: alteração de nome e de senha
- Cada usuário acessa apenas os próprios dados

## Tecnologias

**Backend**
- Java 25
- Spring Boot 4
- Spring Security + JWT (java-jwt)
- Spring Data JPA / Hibernate
- Bean Validation
- Lombok
- PostgreSQL
- JUnit + MockMvc (testes automatizados)

**Frontend**
- React
- Vite
- React Router
- Axios
- CSS

**Publicação**
- Render (backend, via Docker)
- Vercel (frontend)
- Neon (banco PostgreSQL na nuvem)

## Estrutura do projeto

```
meu-bolso/
├── backend/
│   └── src/main/java/com/meubolso/
│       ├── config/
│       ├── controller/
│       ├── dto/
│       ├── entity/
│       ├── enums/
│       ├── exception/
│       ├── repository/
│       ├── security/
│       └── service/
└── frontend/
    └── src/
        ├── components/
        ├── pages/
        ├── routes/
        ├── services/
        └── utils/
```

## Principais endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/auth/register` | Cadastro |
| POST | `/auth/login` | Login |
| GET/PUT | `/users/me` | Ver e editar perfil |
| PUT | `/users/me/password` | Alterar senha |
| GET/POST | `/categories` | Listar e criar categorias |
| GET/PUT/DELETE | `/categories/{id}` | Ver, editar e excluir categoria |
| GET | `/transactions?month=AAAA-MM` | Listar lançamentos do mês |
| POST | `/transactions` | Criar lançamento |
| GET/PUT/DELETE | `/transactions/{id}` | Ver, editar e excluir lançamento |
| GET | `/dashboard?month=AAAA-MM` | Resumo do mês |

## Como executar localmente

Pré-requisitos: JDK 25, Node.js 20+ e um banco PostgreSQL (foi usado o Neon).

**Backend**

1. Crie o arquivo `backend/.env.local` com a connection string do banco:
   ```
   DATABASE_URL=postgresql://usuario:senha@host/banco?sslmode=require
   ```
2. Execute:
   ```
   cd backend
   .\run-local.ps1
   ```
   A API sobe em `http://localhost:8080`.

**Frontend**

1. Crie o arquivo `frontend/.env.local`:
   ```
   VITE_API_URL=http://localhost:8080
   ```
2. Execute:
   ```
   cd frontend
   npm install
   npm run dev
   ```
   A aplicação abre em `http://localhost:5173`.

**Testes do backend**

```
cd backend
.\mvnw.cmd test
```

## Limitações conhecidas

- O backend está no plano gratuito do Render, que desliga o servidor após alguns minutos sem uso. No primeiro acesso, ele pode levar até 2 minutos para responder.
- Não há recuperação de senha por e-mail.

## Melhorias futuras

- Recuperação de senha por e-mail
- Exportação de relatórios
- Metas de economia
- Gráfico de evolução ao longo dos meses
