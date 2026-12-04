import './StatCard.css';

// Card com um número do resumo (ex.: "Entrou R$ 1.500,00").
function StatCard({ label, value, variant = 'neutral', icon }) {
  return (
    <article className={`stat-card stat-card--${variant}`}>
      <span className="stat-card__icon" aria-hidden="true">{icon}</span>
      <div>
        <small>{label}</small>
        <strong>{value}</strong>
      </div>
    </article>
  );
}

export default StatCard;
