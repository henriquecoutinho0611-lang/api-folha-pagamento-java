const URL_BASE_API = '/calculos';

/**
 * Envia os dados do formulário para o endpoint correspondente ao tipo de cálculo
 * e retorna o JSON do holerite ou lança um erro legível em caso de falha.
 */
export async function calcular(tipo, dados) {
  const endpoint = tipo === 'salarioLiquido' ? URL_BASE_API : `${URL_BASE_API}/${tipo}`;
  const resposta = await fetch(endpoint, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(dados)
  });

  if (resposta.ok) {
    return resposta.json();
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
