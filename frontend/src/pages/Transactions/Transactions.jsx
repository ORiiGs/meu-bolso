import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router';

import AppSideBar from '../../components/AppSideBar/AppSideBar';
import { getErrorMessage } from '../../services/api';
import { deleteTransaction, getTransactions } from '../../services/transactionService';
import { currentMonth, formatCurrency, formatDate, formatMonth } from '../../utils/format';

import './Transactions.css';

function Transactions() {
  const navigate = useNavigate();

  const [month, setMonth] = useState(currentMonth());
  const [transactions, setTransactions] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');

  const loadTransactions = useCallback(async () => {
    setIsLoading(true);
    setErrorMessage('');

    try {
      setTransactions(await getTransactions(month));
    } catch (error) {
      setErrorMessage(getErrorMessage(error, 'Não foi possível carregar os lançamentos.'));
    } finally {
      setIsLoading(false);
    }
  }, [month]);

  useEffect(() => {
    loadTransactions();
  }, [loadTransactions]);

  async function handleDelete(transaction) {
    if (!window.confirm(`Excluir o lançamento "${transaction.description}"?`)) {
      return;
    }

    try {
      await deleteTransaction(transaction.id);
      setTransactions((current) => current.filter((item) => item.id !== transaction.id));
    } catch (error) {
      setErrorMessage(getErrorMessage(error, 'Não foi possível excluir o lançamento.'));
    }
  }

  const totalIncome = transactions
    .filter((transaction) => transaction.type === 'INCOME')
    .reduce((sum, transaction) => sum + Number(transaction.amount), 0);

  const totalExpense = transactions
    .filter((transaction) => transaction.type === 'EXPENSE')
    .reduce((sum, transaction) => sum + Number(transaction.amount), 0);

  return (
    <div className="app-layout">
      <AppSideBar />

      <main className="app-content">
        <header className="page-header">
          <div>
            <span className="page-header__tag">Lançamentos</span>
            <h1>Entradas e saídas.</h1>
            <p>Mostrando {formatMonth(month)}.</p>
          </div>

          <div className="page-header__actions">
            <input
              type="month"
              className="month-picker"
              aria-label="Mês"
              value={month}
              onChange={(event) => event.target.value && setMonth(event.target.value)}
            />
            <button type="button" className="button button--primary" onClick={() => navigate('/transactions/new')}>
              + Novo lançamento
            </button>
          </div>
        </header>

        {isLoading && <div className="feedback">Carregando lançamentos...</div>}

        {errorMessage && <div className="feedback feedback--error" role="alert">{errorMessage}</div>}

        {!isLoading && !errorMessage && transactions.length === 0 && (
          <section className="card empty-state">
            <span>🧾</span>
            <h2>Nenhum lançamento neste mês.</h2>
            <p>Registre um gasto ou uma entrada para começar.</p>
            <button type="button" className="button button--primary" onClick={() => navigate('/transactions/new')}>
              Registrar lançamento
            </button>
          </section>
        )}

        {!isLoading && transactions.length > 0 && (
          <>
            <section className="transactions-summary">
              <span>Entradas: <strong className="amount--income">{formatCurrency(totalIncome)}</strong></span>
              <span>Saídas: <strong className="amount--expense">{formatCurrency(totalExpense)}</strong></span>
              <span>{transactions.length} lançamento(s)</span>
            </section>

            <section className="card transactions-table-wrapper">
              <table className="transactions-table">
                <thead>
                  <tr>
                    <th>Data</th>
                    <th>Descrição</th>
                    <th>Categoria</th>
                    <th className="align-right">Valor</th>
                    <th className="align-right">Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {transactions.map((transaction) => {
                    const isIncome = transaction.type === 'INCOME';

                    return (
                      <tr key={transaction.id}>
                        <td>{formatDate(transaction.date)}</td>
                        <td>{transaction.description}</td>
                        <td>
                          <span className="category-tag">
                            <span className="color-dot" style={{ background: transaction.categoryColor }} />
                            {transaction.categoryName}
                          </span>
                        </td>
                        <td className={`align-right ${isIncome ? 'amount--income' : 'amount--expense'}`}>
                          {isIncome ? '+ ' : '- '}{formatCurrency(transaction.amount)}
                        </td>
                        <td className="align-right">
                          <div className="transactions-table__actions">
                            <button type="button" className="button button--ghost button--small"
                              onClick={() => navigate(`/transactions/${transaction.id}/edit`)}>
                              Editar
                            </button>
                            <button type="button" className="button button--danger button--small"
                              onClick={() => handleDelete(transaction)}>
                              Excluir
                            </button>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </section>
          </>
        )}
      </main>
    </div>
  );
}

export default Transactions;
