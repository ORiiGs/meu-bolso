# Como abrir e rodar o Meu Bolso

## 1. Abrir o projeto no VS Code

1. Abra o **VS Code**.
2. Menu **File → Open Folder...** (Arquivo → Abrir Pasta).
3. Escolha a pasta **Documentos\meu-bolso** e clique em **Selecionar pasta**.
4. Se perguntar "Do you trust the authors?", clique em **Yes, I trust the authors**.

Na barra da esquerda aparecem as pastas:

- `backend/` → a API em Java (Spring Boot)
- `frontend/` → as telas em React
- `docs/` → resumo e planejamento do projeto

## 2. Ligar o backend (API)

1. No VS Code, menu **Terminal → New Terminal**. Abre um terminal embaixo.
2. Digite e aperte Enter:

```powershell
cd backend
.\run-local.ps1
```

Se aparecer erro dizendo que scripts estão desabilitados, use este no lugar:

```powershell
powershell -ExecutionPolicy Bypass -File .\run-local.ps1
```

3. Espere aparecer uma linha com **`Started MeubolsoApplication`**. Na primeira vez demora alguns minutos, porque ele baixa as bibliotecas.
4. **Deixe esse terminal aberto.** Se fechar, a API desliga.

## 3. Ligar o frontend (telas)

1. Abra **outro** terminal: clique no **+** no canto do painel do terminal.
2. Digite:

```powershell
cd frontend
npm run dev
```

Se for a primeira vez nesse computador (ou se der erro de pacote faltando), rode antes `npm install`.

3. Vai aparecer `http://localhost:5173`. Segure **Ctrl** e clique nele, ou abra esse endereço no navegador.

## 4. Desligar

Em cada terminal, aperte **Ctrl + C**. Se perguntar algo, digite **S** (ou **Y**) e Enter.

## Observações

- A senha do banco fica no arquivo `backend/.env.local`. Ele **não** vai para o GitHub e não deve ser enviado a ninguém.
- Toda vez que a API é ligada de novo, quem estava logado precisa entrar de novo. É normal.
- Rodar os testes automáticos do backend:

```powershell
cd backend
.\mvnw.cmd test
```
