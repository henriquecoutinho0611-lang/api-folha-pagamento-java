/** Formata valores numéricos para o padrão monetário brasileiro (BRL). */
export function formatarMoeda(valor) {
  return (Number(valor) || 0).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  });
}
