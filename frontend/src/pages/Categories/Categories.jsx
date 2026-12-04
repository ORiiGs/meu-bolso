import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router';

import AppSideBar from '../../components/AppSideBar/AppSideBar';
import { getErrorMessage } from '../../services/api';
import { deleteCategory, getCategories } from '../../services/categoryService';
import { formatCurrency } from '../../utils/format';

import './Categories.css';

function Categories() {
  const navigate = useNavigate();

  const [categories, setCategories] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');

  const loadCategories = useCallback(async () => {
    setIsLoading(true);
    setErrorMessage('');

    try {
      setCategories(await getCategories());
    } catch (error) {
      setErrorMessage(getErrorMessage(error, 'Não foi possível carregar as categorias.'));
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    loadCategories();
  }, [loadCategories]);

  async function handleDelete(category) {
    const confirmed = window.confirm(
      `Excluir a categoria "${category.name}" apaga também os lançamentos dela. Continuar?`,
    );

    if (!confirmed) {
      return;
    }

    try {
      await deleteCategory(category.id);
      setCategories((current) => current.filter((item) => item.id !== category.id));
    } catch (error) {
      setErrorMessage(getErrorMessage(error, 'Não foi possível excluir a categoria.'));
    }
  }

  return (
    <div className="app-layout">
      <AppSideBar />

      <main className="app-content">
        <header className="page-header">
          <div>
            <span className="page-header__tag">Categorias</span>
            <h1>Suas categorias.</h1>
            <p>Agrupe seus lançamentos e defina um limite de gasto por mês.</p>
          </div>

          <button type="button" className="button button--primary" onClick={() => navigate('/categories/new')}>
            + Nova categoria
          </button>
        </header>

        {isLoading && <div className="feedback">Carregando categorias...</div>}

        {errorMessage && <div className="feedback feedback--error" role="alert">{errorMessage}</div>}

        {!isLoading && !errorMessage && categories.length === 0 && (
          <section className="card empty-state">
            <span>🗂️</span>
            <h2>Nenhuma categoria ainda.</h2>
            <p>
              Crie categorias para organizar seus lançamentos, como por exemplo: compras para casa,
              compras pessoais, transporte, etc.
            </p>
            <button type="button" className="button button--primary" onClick={() => navigate('/categories/new')}>
              Criar primeira categoria
            </button>
          </section>
        )}

        {!isLoading && categories.length > 0 && (
          <section className="categories-grid">
            {categories.map((category) => (
              <article className="category-card" key={category.id} style={{ '--category-color': category.color }}>
                <div className="category-card__title">
                  <span className="color-dot" style={{ background: category.color }} />
                  <h2>{category.name}</h2>
                </div>

                <p className="category-card__limit">
                  {category.monthlyLimit
                    ? <>Limite mensal: <strong>{formatCurrency(category.monthlyLimit)}</strong></>
                    : 'Sem limite mensal'}
                </p>

                <footer className="category-card__actions">
                  <button type="button" className="button button--ghost button--small"
                    onClick={() => navigate(`/categories/${category.id}/edit`)}>
                    Editar
                  </button>
                  <button type="button" className="button button--danger button--small"
                    onClick={() => handleDelete(category)}>
                    Excluir
                  </button>
                </footer>
              </article>
            ))}
          </section>
        )}
      </main>
    </div>
  );
}

export default Categories;
