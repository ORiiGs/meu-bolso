# 💰 Meu Bolso

O **Meu Bolso** é uma aplicação fullstack para controle de finanças pessoais. O usuário organiza seus gastos e entradas em categorias, define um limite mensal para cada uma e acompanha, mês a mês, quanto entrou, quanto saiu e para onde o dinheiro foi.

Projeto desenvolvido para o Estágio Supervisionado do curso de Sistemas de Informação.

---

## 📌 Sobre o Projeto

É comum chegar ao fim do mês sem saber ao certo onde o dinheiro foi gasto. O **Meu Bolso** foi criado para facilitar esse controle: cada entrada e cada saída é registrada como um lançamento dentro de uma categoria, e o sistema monta um resumo do mês com o saldo, os gastos por categoria e um aviso quando algum limite é ultrapassado.

---

## ✨ Funcionalidades

* Cadastro e login de usuários com autenticação JWT
* Senhas armazenadas com criptografia (BCrypt)
* Rotas protegidas no frontend e no backend
* CRUD de categorias, com cor e limite mensal opcional
* CRUD de lançamentos (entradas e saídas) vinculados a uma categoria
* Filtro de lançamentos por mês
* Dashboard mensal com total de entradas, saídas e saldo
* Gráfico de gastos por categoria
* Aviso quando uma categoria passa do limite mensal
* Últimos lançamentos do mês
* Perfil do usuário: alteração de nome e de senha
* Cada usuário acessa apenas os próprios dados
* Tratamento de erros com mensagens em português

---

## 🧪 Principais Telas

* **Login**: autenticação do usuário.
* **Cadastro**: criação de nova conta.
* **Dashboard**: resumo do mês com entradas, saídas, saldo, gastos por categoria e avisos de limite.
* **Categorias**: listagem, criação, edição e exclusão de categorias.
* **Lançamentos**: listagem por mês, criação, edição e exclusão de entradas e saídas.
* **Perfil**: alteração de nome e de senha.

---

## 🔗 Links do Projeto

* **Frontend Web**: `https://meu-bolso-rii-gs.vercel.app`
* **Backend/API**: `https://meu-bolso-api-h9in.onrender.com`
* **Repositório**: `https://github.com/ORiiGs/meu-bolso`

---

## 🛠️ Tecnologias Utilizadas

### Backend

* Java 25
* Spring Boot 4
* Spring Security + JWT (java-jwt)
* Spring Data JPA / Hibernate
* Bean Validation
* Lombok
* PostgreSQL
* JUnit + MockMvc (testes automatizados)

### Frontend

* React
* Vite
* React Router
* Axios
* CSS

### Deploy e Serviços Externos

* Render (backend, via Docker)
* Vercel (frontend)
* Neon (banco PostgreSQL na nuvem)

---

## 📂 Estrutura do Projeto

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
├── frontend/
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── routes/
│       ├── services/
│       └── utils/
└── docs/
    └── images/
```

---

## 📡 Principais Endpoints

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

---

## 🚀 Como Executar o Projeto

Pré-requisitos: JDK 25, Node.js 20+ e um banco PostgreSQL (foi usado o Neon).

### Backend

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

### Frontend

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

### Testes do backend

```
cd backend
.\mvnw.cmd test
```

Um passo a passo mais detalhado está no arquivo [COMO-RODAR.md](COMO-RODAR.md).

---

## 📷 Capturas de Tela (prints)

Os prints disponíveis em `docs/images/` mostram as telas da aplicação com dados de exemplo:

* `docs/images/login.png`: Tela de login.
* `docs/images/cadastro.png`: Tela de cadastro de novo usuário.
* `docs/images/dashboard.png`: Dashboard com o resumo do mês, gastos por categoria e aviso de limite.
* `docs/images/categorias.png`: Listagem de categorias.
* `docs/images/categoria-nova.png`: Formulário de nova categoria.
* `docs/images/categoria-editar.png`: Edição de uma categoria com limite mensal.
* `docs/images/lancamentos.png`: Lançamentos do mês.
* `docs/images/lancamento-novo.png`: Formulário de novo lançamento.
* `docs/images/lancamento-editar.png`: Edição de um lançamento.
* `docs/images/perfil.png`: Perfil do usuário.
* `docs/images/pagina-nao-encontrada.png`: Página exibida para endereços que não existem.

---

## 🚧 Limitações e Melhorias Futuras

* O backend está no plano gratuito do Render, que desliga o servidor após alguns minutos sem uso. No primeiro acesso, ele pode levar até 2 minutos para responder.
* Não há recuperação de senha por e-mail.

Melhorias que podem ser adicionadas futuramente:

* Recuperação de senha por e-mail
* Exportação de relatórios
* Metas de economia
* Gráfico de evolução ao longo dos meses
* Lançamentos recorrentes

---

## 📌 Status do Projeto

Projeto concluído e publicado, com frontend na Vercel, backend no Render e banco de dados no Neon.

---

## 👨‍💻 Desenvolvido por

**Pedro Henrique Grisi Coelho**
GitHub: [ORiiGs](https://github.com/ORiiGs)
