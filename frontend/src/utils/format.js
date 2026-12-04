// Funções de formatação usadas em várias telas.

const currencyFormatter = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
});

// 1234.5 -> "R$ 1.234,50"
export function formatCurrency(value) {
  return currencyFormatter.format(Number(value) || 0);
}

// "2026-12-31" -> "31/12/2026"
// Monta a data a partir do texto, sem usar new Date(), que no fuso do
// Brasil faria a data "voltar" um dia.
export function formatDate(isoDate) {
  if (!isoDate) {
    return '';
  }

  const [year, month, day] = isoDate.split('-');
  return `${day}/${month}/${year}`;
}

// "1.234,56" -> 1234.56   |   "12,5" -> 12.5   |   "10" -> 10
// Retorna NaN se o texto não for um número.
export function parseAmount(text) {
  const cleaned = String(text).trim().replace(/\s/g, '').replace('R$', '');

  if (!/^\d{1,3}(\.\d{3})*(,\d{1,2})?$|^\d+(,\d{1,2})?$|^\d+(\.\d{1,2})?$/.test(cleaned)) {
    return Number.NaN;
  }

  // Com vírgula: os pontos são de milhar. Sem vírgula e com 3 dígitos depois
  // do ponto (ex.: "1.234"): também é milhar.
  if (cleaned.includes(',') || /\.\d{3}$/.test(cleaned)) {
    return Number(cleaned.replace(/\./g, '').replace(',', '.'));
  }

  return Number(cleaned);
}

// 1234.5 -> "1234,50" (para preencher o campo de valor ao editar)
export function amountToInput(value) {
  return Number(value).toFixed(2).replace('.', ',');
}

// Data de hoje no formato "AAAA-MM-DD", no fuso do computador.
export function today() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${now.getFullYear()}-${month}-${day}`;
}

// Mês atual no formato "AAAA-MM".
export function currentMonth() {
  return today().slice(0, 7);
}

// "2026-12" -> "dezembro de 2026"
export function formatMonth(yearMonth) {
  const [year, month] = yearMonth.split('-').map(Number);
  return new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric' })
    .format(new Date(year, month - 1, 1));
}
