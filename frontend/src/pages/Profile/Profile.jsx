import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router';

import AppSideBar from '../../components/AppSideBar/AppSideBar';
import { getErrorMessage, getFieldErrors } from '../../services/api';
import { clearAuthData, saveAuthUser } from '../../services/authStorage';
import { getProfile, updateName, updatePassword } from '../../services/userService';

import './Profile.css';

const initialPasswordData = {
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
};

function Profile() {
  const navigate = useNavigate();

  const [profile, setProfile] = useState(null);
  const [name, setName] = useState('');
  const [nameMessage, setNameMessage] = useState({ type: '', text: '' });
  const [isSavingName, setIsSavingName] = useState(false);

  const [passwordData, setPasswordData] = useState(initialPasswordData);
  const [passwordMessage, setPasswordMessage] = useState({ type: '', text: '' });
  const [passwordErrors, setPasswordErrors] = useState({});
  const [isSavingPassword, setIsSavingPassword] = useState(false);

  const [errorMessage, setErrorMessage] = useState('');

  useEffect(() => {
    async function loadProfile() {
      try {
        const data = await getProfile();
        setProfile(data);
        setName(data.name);
      } catch (error) {
        setErrorMessage(getErrorMessage(error, 'Não foi possível carregar o perfil.'));
      }
    }

    loadProfile();
  }, []);

  async function handleNameSubmit(event) {
    event.preventDefault();
    setNameMessage({ type: '', text: '' });
    setIsSavingName(true);

    try {
      const updatedUser = await updateName(name);
      setProfile(updatedUser);
      saveAuthUser(updatedUser);
      setNameMessage({ type: 'success', text: 'Nome atualizado.' });
    } catch (error) {
      const fieldErrors = getFieldErrors(error);
      setNameMessage({
        type: 'error',
        text: fieldErrors.name || getErrorMessage(error, 'Não foi possível atualizar o nome.'),
      });
    } finally {
      setIsSavingName(false);
    }
  }

  function handlePasswordChange(event) {
    const { name: field, value } = event.target;
    setPasswordData((current) => ({ ...current, [field]: value }));
  }

  async function handlePasswordSubmit(event) {
    event.preventDefault();
    setPasswordMessage({ type: '', text: '' });
    setPasswordErrors({});

    if (passwordData.newPassword !== passwordData.confirmPassword) {
      setPasswordErrors({ confirmPassword: 'As senhas não são iguais' });
      return;
    }

    setIsSavingPassword(true);

    try {
      await updatePassword({
        currentPassword: passwordData.currentPassword,
        newPassword: passwordData.newPassword,
      });
      setPasswordData(initialPasswordData);
      setPasswordMessage({ type: 'success', text: 'Senha alterada com sucesso.' });
    } catch (error) {
      setPasswordErrors(getFieldErrors(error));
      setPasswordMessage({
        type: 'error',
        text: getErrorMessage(error, 'Não foi possível alterar a senha.'),
      });
    } finally {
      setIsSavingPassword(false);
    }
  }

  function handleLogout() {
    clearAuthData();
    navigate('/login');
  }

  return (
    <div className="app-layout">
      <AppSideBar />

      <main className="app-content">
        <header className="page-header">
          <div>
            <span className="page-header__tag">Perfil</span>
            <h1>Sua conta.</h1>
            <p>{profile ? profile.email : 'Carregando...'}</p>
          </div>

          <button type="button" className="button button--ghost" onClick={handleLogout}>
            Sair da conta
          </button>
        </header>

        {errorMessage && <div className="feedback feedback--error" role="alert">{errorMessage}</div>}

        <section className="profile-grid">
          <form className="form card" onSubmit={handleNameSubmit}>
            <h2 className="profile-card__title">Dados pessoais</h2>

            {nameMessage.text && (
              <div className={`feedback feedback--${nameMessage.type}`} role="status">{nameMessage.text}</div>
            )}

            <div className="form__group">
              <label htmlFor="name">Nome</label>
              <input id="name" type="text" maxLength={80} value={name}
                onChange={(event) => setName(event.target.value)} required />
            </div>

            <div className="form__group">
              <label htmlFor="email">E-mail</label>
              <input id="email" type="email" value={profile?.email || ''} disabled />
              <span className="form__hint">O e-mail não pode ser alterado.</span>
            </div>

            <div className="form__actions">
              <button type="submit" className="button button--primary" disabled={isSavingName || !profile}>
                {isSavingName ? 'Salvando...' : 'Salvar nome'}
              </button>
            </div>
          </form>

          <form className="form card" onSubmit={handlePasswordSubmit}>
            <h2 className="profile-card__title">Alterar senha</h2>

            {passwordMessage.text && (
              <div className={`feedback feedback--${passwordMessage.type}`} role="status">
                {passwordMessage.text}
              </div>
            )}

            <div className="form__group">
              <label htmlFor="currentPassword">Senha atual</label>
              <input id="currentPassword" name="currentPassword" type="password" autoComplete="current-password"
                value={passwordData.currentPassword} onChange={handlePasswordChange} required />
            </div>

            <div className="form__group">
              <label htmlFor="newPassword">Nova senha</label>
              <input id="newPassword" name="newPassword" type="password" autoComplete="new-password" minLength={6}
                value={passwordData.newPassword} onChange={handlePasswordChange} required />
              {passwordErrors.newPassword && (
                <span className="form__field-error">{passwordErrors.newPassword}</span>
              )}
            </div>

            <div className="form__group">
              <label htmlFor="confirmPassword">Confirmar nova senha</label>
              <input id="confirmPassword" name="confirmPassword" type="password" autoComplete="new-password"
                value={passwordData.confirmPassword} onChange={handlePasswordChange} required />
              {passwordErrors.confirmPassword && (
                <span className="form__field-error">{passwordErrors.confirmPassword}</span>
              )}
            </div>

            <div className="form__actions">
              <button type="submit" className="button button--primary" disabled={isSavingPassword}>
                {isSavingPassword ? 'Alterando...' : 'Alterar senha'}
              </button>
            </div>
          </form>
        </section>
      </main>
    </div>
  );
}

export default Profile;
