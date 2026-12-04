import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router';

import AppSideBar from '../../components/AppSideBar/AppSideBar';
import { getErrorMessage, getFieldErrors } from '../../services/api';
import { getCategories } from '../../services/categoryService';
import {
  createTransaction,
  getTransactionById,
  updateTransaction,
} from '../../services/transactionService';
import { amountToInput, parseAmount, today } from '../../utils/format';

import './TransactionForm.css';

const initialFormData = {
  type: 'EXPENSE',
  description: '',
  amount: '',
  date: today(),
  categoryId: '',
};

// Serve para criar (/transactions/new) e para editar (/transactions/:id/edit).
function TransactionForm() {
  const navigate = useNavigate();
  const { id } = useParams();
  const isEditing = Boolean(id);

  const [formData, setFormData] = useState(initialFormData);
  const [categories, setCategories] = useState([]);
  const [errorMessage, setErrorMessage] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [isLoading, setIsLoading] = useState(true);
  const [isSaving, setIsSaving] = useState(false);

  useEffect(() => {
    async function loadData() {
      try {
        const categoryList = await getCategories();
        setCategories(categoryList);

        if (isEditing) {
          const transaction = await getTransactionById(id);
          setFormData({
            type: transaction.type,
            description: transaction.description,
            amount: amountToInput(transaction.amount),
            date: transaction.date,
            categoryId: String(transaction.categoryId),
          });
        } else if (categoryList.length > 0) {
          setFormData((current) => ({ ...current, categoryId: String(categoryList[0].id) }));
        }
      } catch (error) {
        setErrorMessage(getErrorMessage(error, 'Não foi possível carregar os dados.'));
      } finally {
        setIsLoading(false);
      }
    }

    loadData();
  }, [id, isEditing]);

  function handleChange(event) {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage('');
    setFieldErrors({});

    const amount = parseAmount(formData.amount);

    if (Number.isNaN(amount) || amount <= 0) {
      setFieldErrors({ amount: 'Informe um valor maior que zero, ex.: 95,90 ou 1.250,00' });
      return;
    }

    const transactionData = {
      type: formData.type,
      description: formData.description,
      amount,
      date: formData.date,
      categoryId: Number(formData.categoryId),
    };

    setIsSaving(true);

    try {
      if (isEditing) {
        await updateTransaction(id, transactionData);
      } else {
        await createTransaction(transactionData);
      }

      navigate('/transactions');
    } catch (error) {
      setFieldErrors(getFieldErrors(error));
      setErrorMessage(getErrorMessage(error, 'Não foi possível salvar o lançamento.'));
    } finally {
      setIsSaving(false);
    }
  }

  function renderContent() {
    if (isLoading) {
      return <div className="feedback">Carregando...</div>;
    }

    if (categories.length === 0) {
      return (
        <section className="card empty-state">
          <span>🗂️</span>
          <h2>Crie uma categoria primeiro.</h2>
          <p>Todo lançamento pertence a uma categoria, como Mercado ou Salário.</p>
          <Link to="/categories/new" className="button button--primary">Criar categoria</Link>
        </section>
      );
    }

    return (
      <form className="form card" onSubmit={handleSubmit}>
        {errorMessage && <div className="feedback feedback--error" role="alert">{errorMessage}</div>}

        <div className="type-toggle" role="radiogroup" aria-label="Tipo do lançamento">
          <label className={`type-toggle__option ${formData.type === 'EXPENSE' ? 'type-toggle__option--expense' : ''}`}>
            <input type="radio" name="type" value="EXPENSE"
              checked={formData.type === 'EXPENSE'} onChange={handleChange} />
            Saída (gasto)
          </label>
          <label className={`type-toggle__option ${formData.type === 'INCOME' ? 'type-toggle__option--income' : ''}`}>
            <input type="radio" name="type" value="INCOME"
              checked={formData.type === 'INCOME'} onChange={handleChange} />
            Entrada
          </label>
        </div>

        <div className="form__group">
          <label htmlFor="description">Descrição</label>
          <input id="description" name="description" type="text" maxLength={100}
            placeholder={formData.type === 'INCOME' ? 'Ex.: Salário' : 'Ex.: Compras do mês'}
            value={formData.description} onChange={handleChange} required />
          {fieldErrors.description && <span className="form__field-error">{fieldErrors.description}</span>}
        </div>

        <div className="form__row">
          <div className="form__group">
            <label htmlFor="amount">Valor (R$)</label>
            <input id="amount" name="amount" type="text" inputMode="decimal" placeholder="Ex.: 95,90"
              value={formData.amount} onChange={handleChange} required />
            {fieldErrors.amount && <span className="form__field-error">{fieldErrors.amount}</span>}
          </div>

          <div className="form__group">
            <label htmlFor="date">Data</label>
            <input id="date" name="date" type="date" style={{ colorScheme: 'dark' }}
              value={formData.date} onChange={handleChange} required />
            {fieldErrors.date && <span className="form__field-error">{fieldErrors.date}</span>}
          </div>
        </div>

        <div className="form__group">
          <label htmlFor="categoryId">Categoria</label>
          <select id="categoryId" name="categoryId" value={formData.categoryId} onChange={handleChange} required>
            {categories.map((category) => (
              <option key={category.id} value={category.id}>{category.name}</option>
            ))}
          </select>
          {fieldErrors.categoryId && <span className="form__field-error">{fieldErrors.categoryId}</span>}
        </div>

        <div className="form__actions">
          <button type="button" className="button button--ghost" onClick={() => navigate('/transactions')}>
            Cancelar
          </button>
          <button type="submit" className="button button--primary" disabled={isSaving}>
            {isSaving ? 'Salvando...' : 'Salvar lançamento'}
          </button>
        </div>
      </form>
    );
  }

  return (
    <div className="app-layout">
      <AppSideBar />

      <main className="app-content">
        <header className="page-header">
          <div>
            <span className="page-header__tag">{isEditing ? 'Editar lançamento' : 'Novo lançamento'}</span>
            <h1>{isEditing ? 'Editar lançamento.' : 'Registrar lançamento.'}</h1>
            <p>Informe se o dinheiro entrou ou saiu, o valor, a data e a categoria.</p>
          </div>

          <button type="button" className="button button--ghost" onClick={() => navigate('/transactions')}>
            Voltar
          </button>
        </header>

        {renderContent()}
      </main>
    </div>
  );
}

export default TransactionForm;
