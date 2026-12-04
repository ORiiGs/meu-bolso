Como abrir e rodar

1. abrir o projeto no VS Code (File -> Open folder)

2. ligar o backend (API)

1. No VS Code, Vá em Terminal -> New Terminal
2. Digite e aperte Enter:

cd backend
.\run-local.ps1

Se aparecer erro dizendo que scripts estão desabilitados, use este no lugar:

powershell -ExecutionPolicy Bypass -File .\run-local.ps1

3. Espere aparecer uma linha com **`Started MeubolsoApplication`**. Na primeira vez demora um pouco, porque ele baixa as bibliotecas.
4. Deixe esse terminal aberto. Se fechar, a API desliga.

3. ligar o frontend (telas)

1. Abra outro terminal do mesmo jeito que o primeiro
2. Digite:

cd frontend
npm run dev

Se for a primeira vez nesse computador (ou se der erro de pacote faltando), rode antes `npm install`.

3. Vai aparecer `http://localhost:5173`. Segure Ctrl e clique nele, ou abre no navegador.

4. pra desligar

Em cada terminal, aperte **Ctrl + C**. Se perguntar algo, digite S (ou Y) e da Enter.

## Observações

- A senha do banco fica no arquivo `backend/.env.local`. Ele não vai para o GitHub e não deve ser enviado a ninguém.
- Toda vez que a API é ligada de novo, quem estava logado precisa entrar de novo. É normal.
- Rodar os testes automáticos do backend:

cd backend
.\mvnw.cmd test

