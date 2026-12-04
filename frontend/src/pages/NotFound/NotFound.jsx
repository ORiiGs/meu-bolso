import { Link } from 'react-router';

function NotFound() {
  return (
    <main className="empty-state" style={{ minHeight: '100vh', display: 'grid', placeContent: 'center' }}>
      <span>🔎</span>
      <h2>Página não encontrada</h2>
      <p>O endereço que você acessou não existe.</p>
      <Link to="/dashboard" className="button button--primary">Voltar ao início</Link>
    </main>
  );
}

export default NotFound;
