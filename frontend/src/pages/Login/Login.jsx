import { useState } from 'react';
import { Link, useNavigate } from 'react-router';

import { getErrorMessage } from '../../services/api';
import { login } from '../../services/authService';
import { saveAuthData } from '../../services/authStorage';

import './Login.css';

function Login() {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({ email: '', password: '' });
  const [errorMessage, setErrorMessage] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  function handleChange(event) {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage('');
    setIsLoading(true);

    try {
      const authData = await login(formData);
      saveAuthData(authData);
      navigate('/dashboard');
    } catch (error) {
      setErrorMessage(getErrorMessage(error, 'Não foi possível entrar. Tente novamente.'));
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-intro">
        <span className="auth-intro__logo">R$</span>
        <h1>Meu Bolso</h1>
        <p>
          Organize seus gastos por categoria, acompanhe o que entra e o que sai
          e descubra para onde o seu dinheiro vai no fim do mês.
        </p>
        <ul>
          <li>Lançamentos de entradas e saídas</li>
          <li>Limite mensal por categoria</li>
          <li>Resumo do mês com gráfico</li>
        </ul>
      </section>

      <section className="auth-card">
        <h2>Entrar</h2>
        <p className="auth-card__subtitle">Acesse sua conta para continuar.</p>

        <form className="form" onSubmit={handleSubmit}>
          {errorMessage && (
            <div className="feedback feedback--error" role="alert">{errorMessage}</div>
          )}

          <div className="form__group">
            <label htmlFor="email">E-mail</label>
            <input
              id="email"
              name="email"
              type="email"
              placeholder="voce@email.com"
              autoComplete="email"
              value={formData.email}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form__group">
            <label htmlFor="password">Senha</label>
            <input
              id="password"
              name="password"
              type="password"
              placeholder="Sua senha"
              autoComplete="current-password"
              value={formData.password}
              onChange={handleChange}
              required
            />
          </div>

          <button type="submit" className="button button--primary" disabled={isLoading}>
            {isLoading ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <p className="auth-card__switch">
          Ainda não tem conta? <Link to="/register">Cadastre-se</Link>
        </p>
      </section>
    </main>
  );
}

export default Login;
