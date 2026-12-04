import { useState } from 'react';
import { Link, useNavigate } from 'react-router';

import { getErrorMessage, getFieldErrors } from '../../services/api';
import { register } from '../../services/authService';
import { saveAuthData } from '../../services/authStorage';

import '../Login/Login.css';

const initialFormData = {
  name: '',
  email: '',
  password: '',
  confirmPassword: '',
};

function Register() {
  const navigate = useNavigate();

  const [formData, setFormData] = useState(initialFormData);
  const [errorMessage, setErrorMessage] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [isLoading, setIsLoading] = useState(false);

  function handleChange(event) {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage('');
    setFieldErrors({});

    if (formData.password !== formData.confirmPassword) {
      setFieldErrors({ confirmPassword: 'As senhas não são iguais' });
      return;
    }

    setIsLoading(true);

    try {
      const authData = await register({
        name: formData.name,
        email: formData.email,
        password: formData.password,
      });

      saveAuthData(authData);
      navigate('/dashboard');
    } catch (error) {
      setFieldErrors(getFieldErrors(error));
      setErrorMessage(getErrorMessage(error, 'Não foi possível criar a conta. Verifique os dados.'));
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-intro">
        <span className="auth-intro__logo">R$</span>
        <h1>Crie sua conta</h1>
        <p>
          Em poucos segundos você começa a registrar seus gastos e entende
          melhor como usa o seu dinheiro.
        </p>
      </section>

      <section className="auth-card">
        <h2>Cadastro</h2>
        <p className="auth-card__subtitle">Preencha seus dados.</p>

        <form className="form" onSubmit={handleSubmit}>
          {errorMessage && (
            <div className="feedback feedback--error" role="alert">{errorMessage}</div>
          )}

          <div className="form__group">
            <label htmlFor="name">Nome</label>
            <input id="name" name="name" type="text" placeholder="Seu nome" autoComplete="name"
              value={formData.name} onChange={handleChange} required />
            {fieldErrors.name && <span className="form__field-error">{fieldErrors.name}</span>}
          </div>

          <div className="form__group">
            <label htmlFor="email">E-mail</label>
            <input id="email" name="email" type="email" placeholder="voce@email.com" autoComplete="email"
              value={formData.email} onChange={handleChange} required />
            {fieldErrors.email && <span className="form__field-error">{fieldErrors.email}</span>}
          </div>

          <div className="form__row">
            <div className="form__group">
              <label htmlFor="password">Senha</label>
              <input id="password" name="password" type="password" placeholder="Mínimo 6 caracteres"
                autoComplete="new-password" minLength={6}
                value={formData.password} onChange={handleChange} required />
              {fieldErrors.password && <span className="form__field-error">{fieldErrors.password}</span>}
            </div>

            <div className="form__group">
              <label htmlFor="confirmPassword">Confirmar senha</label>
              <input id="confirmPassword" name="confirmPassword" type="password" placeholder="Repita a senha"
                autoComplete="new-password"
                value={formData.confirmPassword} onChange={handleChange} required />
              {fieldErrors.confirmPassword && (
                <span className="form__field-error">{fieldErrors.confirmPassword}</span>
              )}
            </div>
          </div>

          <button type="submit" className="button button--primary" disabled={isLoading}>
            {isLoading ? 'Criando conta...' : 'Criar conta'}
          </button>
        </form>

        <p className="auth-card__switch">
          Já tem conta? <Link to="/login">Entrar</Link>
        </p>
      </section>
    </main>
  );
}

export default Register;
