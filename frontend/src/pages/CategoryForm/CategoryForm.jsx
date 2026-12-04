import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router';

import AppSideBar from '../../components/AppSideBar/AppSideBar';
import { getErrorMessage, getFieldErrors } from '../../services/api';
import { createCategory, getCategoryById, updateCategory } from '../../services/categoryService';
import { amountToInput, parseAmount } from '../../utils/format';

const initialFormData = {
  name: '',
  color: '#10b981',
  monthlyLimit: '',
};

// Serve para criar (/categories/new) e para editar (/categories/:id/edit).
function CategoryForm() {
  const navigate = useNavigate();
  const { id } = useParams();
  const isEditing = Boolean(id);

  const [formData, setFormData] = useState(initialFormData);
  const [errorMessage, setErrorMessage] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [isLoading, setIsLoading] = useState(isEditing);
  const [isSaving, setIsSaving] = useState(false);

  useEffect(() => {
    if (!isEditing) {
      return;
    }

    async function loadCategory() {
      try {
        const category = await getCategoryById(id);
        setFormData({
          name: category.name,
          color: category.color,
          monthlyLimit: category.monthlyLimit ? amountToInput(category.monthlyLimit) : '',
        });
      } catch (error) {
        setErrorMessage(getErrorMessage(error, 'Não foi possível carregar a categoria.'));
      } finally {
        setIsLoading(false);
      }
    }

    loadCategory();
  }, [id, isEditing]);

  function handleChange(event) {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage('');
    setFieldErrors({});

    let monthlyLimit = null;

    if (formData.monthlyLimit.trim()) {
      monthlyLimit = parseAmount(formData.monthlyLimit);

      if (Number.isNaN(monthlyLimit) || monthlyLimit <= 0) {
        setFieldErrors({ monthlyLimit: 'Informe um valor maior que zero, ex.: 500 ou 1.250,90' });
        return;
      }
    }

    const categoryData = {
      name: formData.name,
      color: formData.color,
      monthlyLimit,
    };

    setIsSaving(true);

    try {
      if (isEditing) {
        await updateCategory(id, categoryData);
      } else {
        await createCategory(categoryData);
      }

      navigate('/categories');
    } catch (error) {
      setFieldErrors(getFieldErrors(error));
      setErrorMessage(getErrorMessage(error, 'Não foi possível salvar a categoria.'));
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <div className="app-layout">
      <AppSideBar />

      <main className="app-content">
        <header className="page-header">
          <div>
            <span className="page-header__tag">{isEditing ? 'Editar categoria' : 'Nova categoria'}</span>
            <h1>{isEditing ? 'Editar categoria.' : 'Adicionar categoria.'}</h1>
            <p>O limite mensal é opcional. Se for ultrapassado, o dashboard avisa.</p>
          </div>

          <button type="button" className="button button--ghost" onClick={() => navigate('/categories')}>
            Voltar
          </button>
        </header>

        {isLoading ? (
          <div className="feedback">Carregando categoria...</div>
        ) : (
          <form className="form card" onSubmit={handleSubmit}>
            {errorMessage && <div className="feedback feedback--error" role="alert">{errorMessage}</div>}

            <div className="form__group">
              <label htmlFor="name">Nome</label>
              <input id="name" name="name" type="text" placeholder="Ex.: Mercado" maxLength={50}
                value={formData.name} onChange={handleChange} required />
              {fieldErrors.name && <span className="form__field-error">{fieldErrors.name}</span>}
            </div>

            <div className="form__row">
              <div className="form__group">
                <label htmlFor="color">Cor</label>
                <input id="color" name="color" type="color" value={formData.color} onChange={handleChange} />
                {fieldErrors.color && <span className="form__field-error">{fieldErrors.color}</span>}
              </div>

              <div className="form__group">
                <label htmlFor="monthlyLimit">Limite mensal (R$)</label>
                <input id="monthlyLimit" name="monthlyLimit" type="text" inputMode="decimal"
                  placeholder="Ex.: 500,00 (opcional)"
                  value={formData.monthlyLimit} onChange={handleChange} />
                {fieldErrors.monthlyLimit && (
                  <span className="form__field-error">{fieldErrors.monthlyLimit}</span>
                )}
              </div>
            </div>

            <div className="form__actions">
              <button type="button" className="button button--ghost" onClick={() => navigate('/categories')}>
                Cancelar
              </button>
              <button type="submit" className="button button--primary" disabled={isSaving}>
                {isSaving ? 'Salvando...' : 'Salvar categoria'}
              </button>
            </div>
          </form>
        )}
      </main>
    </div>
  );
}

export default CategoryForm;
