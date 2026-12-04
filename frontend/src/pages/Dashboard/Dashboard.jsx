import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router';

import AppSideBar from '../../components/AppSideBar/AppSideBar';
import CategoryBars from '../../components/CategoryBars/CategoryBars';
import StatCard from '../../components/StatCard/StatCard';
import { getErrorMessage } from '../../services/api';
import { getAuthUser } from '../../services/authStorage';
import { getDashboard } from '../../services/dashboardService';
import { currentMonth, formatCurrency, formatDate, formatMonth } from '../../utils/format';

import './Dashboard.css';

function Dashboard() {
  const navigate = useNavigate();
  const user = getAuthUser();

  const [month, setMonth] = useState(currentMonth());
  const [dashboard, setDashboard] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');

  const loadDashboard = useCallback(async () => {
    setIsLoading(true);
    setErrorMessage('');

    try {
      setDashboard(await getDashboard(month));
    } catch (error) {
      setErrorMessage(getErrorMessage(error, 'Não foi possível carregar o resumo do mês.'));
    } finally {
      setIsLoading(false);
    }
  }, [month]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const overLimitCategories = dashboard?.expensesByCategory.filter((category) => category.overLimit) || [];
  const balance = Number(dashboard?.balance || 0);

  return (
    <div className="app-layout">
      <AppSideBar />

      <main className="app-content">
        <header className="page-header">
          <div>
            <span className="page-header__tag">Visão geral</span>
            <h1>Olá, {user?.name?.split(' ')[0] || 'tudo bem'}.</h1>
            <p>Resumo de {formatMonth(month)}.</p>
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
              + Lançamento
            </button>
          </div>
        </header>

        {isLoading && <div className="feedback">Carregando resumo do mês...</div>}

        {errorMessage && <div className="feedback feedback--error" role="alert">{errorMessage}</div>}

        {!isLoading && !errorMessage && dashboard && (
          <>
            <section className="dashboard-stats">
              <StatCard label="Entrou" value={formatCurrency(dashboard.totalIncome)} variant="income" icon="↓" />
              <StatCard label="Saiu" value={formatCurrency(dashboard.totalExpense)} variant="expense" icon="↑" />
              <StatCard
                label="Saldo do mês"
                value={formatCurrency(balance)}
                variant={balance < 0 ? 'negative' : 'neutral'}
                icon="="
              />
            </section>

            {overLimitCategories.length > 0 && (
              <section className="dashboard-alerts">
                {overLimitCategories.map((category) => (
                  <div className="dashboard-alert" key={category.categoryId} role="alert">
                    ⚠ <strong>{category.name}</strong> passou do limite ({formatCurrency(category.monthlyLimit)}):
                    gasto de {formatCurrency(category.total)}.
                  </div>
                ))}
              </section>
            )}

            <section className="dashboard-grid">
              <article className="card">
                <h2 className="dashboard-card__title">Gastos por categoria</h2>
                <CategoryBars categories={dashboard.expensesByCategory} />
              </article>

              <article className="card">
                <div className="dashboard-card__header">
                  <h2 className="dashboard-card__title">Últimos lançamentos</h2>
                  <Link to="/transactions">Ver todos</Link>
                </div>

                {dashboard.recentTransactions.length === 0 ? (
                  <p className="dashboard-empty">Nenhum lançamento neste mês.</p>
                ) : (
                  <ul className="recent-list">
                    {dashboard.recentTransactions.map((transaction) => {
                      const isIncome = transaction.type === 'INCOME';

                      return (
                        <li key={transaction.id}>
                          <span className="color-dot" style={{ background: transaction.categoryColor }} />
                          <div className="recent-list__info">
                            <strong>{transaction.description}</strong>
                            <small>{formatDate(transaction.date)} · {transaction.categoryName}</small>
                          </div>
                          <strong className={isIncome ? 'amount--income' : 'amount--expense'}>
                            {isIncome ? '+ ' : '- '}{formatCurrency(transaction.amount)}
                          </strong>
                        </li>
                      );
                    })}
                  </ul>
                )}
              </article>
            </section>
          </>
        )}
      </main>
    </div>
  );
}

export default Dashboard;
