const URL_BASE_API = '/calculos';

const CAMPOS_PADRAO_REQUEST = {
  descontarValeTransporte: false,
  diasTrabalhados: 30,
  mesesTrabalhados: 12,
  saldoFgts: 0,
  numeroDeSolicitacao: 1,
  trabalhoNoPeriodo: 0,
  feriasVencidas: false
};

/**
 * Envia os dados do formulário para o endpoint correspondente ao tipo de cálculo
 * e retorna o JSON do resultado (ou null se o corpo vier vazio) ou lança erro legível.
 */
export async function calcular(tipo, dados) {
  const endpoint = tipo === 'salarioLiquido' ? URL_BASE_API : `${URL_BASE_API}/${tipo}`;
  const payload = { ...CAMPOS_PADRAO_REQUEST, ...dados };
  const resposta = await fetch(endpoint, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });

  if (resposta.ok) {
    const texto = await resposta.text();
    return texto ? JSON.parse(texto) : null;
  }

  // Tenta extrair a mensagem de erro retornada pelo Spring Boot.
  try {
    const erro = await resposta.json();
    throw new Error(erro.message || erro.error || `Erro no servidor (status: ${resposta.status})`);
  } catch (erro) {
    if (erro instanceof SyntaxError) {
      throw new Error(`Erro no servidor (status: ${resposta.status})`);
    }
    throw erro;
  }
}

/** Formata a mensagem de erro de rede/servidor para exibição ao usuário. */
export function formatarErroApi(causa) {
  return causa.message === 'Failed to fetch'
    ? 'O servidor Java está desligado ou o endereço da API está errado.'
    : causa.message;
}
