import { formatCurrency } from '../../utils/format';

import './CategoryBars.css';

// Gráfico de barras feito só com CSS: a largura de cada barra é
// proporcional ao maior gasto do mês.
function CategoryBars({ categories }) {
  if (categories.length === 0) {
    return <p className="category-bars__empty">Nenhum gasto neste mês.</p>;
  }

  const highestTotal = Math.max(...categories.map((category) => Number(category.total)));

  return (
    <ul className="category-bars">
      {categories.map((category) => {
        const width = highestTotal > 0 ? (Number(category.total) / highestTotal) * 100 : 0;

        return (
          <li key={category.categoryId} className="category-bars__item">
            <div className="category-bars__label">
              <span className="color-dot" style={{ background: category.color }} />
              <span className="category-bars__name">{category.name}</span>
              <strong className={category.overLimit ? 'amount--expense' : ''}>
                {formatCurrency(category.total)}
              </strong>
            </div>

            <div className="category-bars__track">
              <div
                className="category-bars__fill"
                style={{ width: `${width}%`, background: category.color }}
              />
            </div>

            {category.monthlyLimit && (
              <small className="category-bars__limit">
                Limite: {formatCurrency(category.monthlyLimit)}
              </small>
            )}
          </li>
        );
      })}
    </ul>
  );
}

export default CategoryBars;
