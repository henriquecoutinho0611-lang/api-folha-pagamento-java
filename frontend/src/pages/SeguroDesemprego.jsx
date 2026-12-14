import React, { useState } from 'react';
import { calcular, formatarErroApi } from '../api/calculos';
import { formatarMoeda } from '../formatters';

const DICA_POR_SOLICITACAO = {
  1: 'É preciso ter pelo menos 12 meses trabalhados nos últimos 18 meses. Se ficou menos tempo neste emprego, some os meses de empregos anteriores.',
  2: 'É preciso ter pelo menos 9 meses trabalhados nos últimos 12 meses. Se ficou menos tempo neste emprego, some os meses de empregos anteriores.',
  3: 'É preciso ter trabalhado nos 6 meses imediatamente anteriores à demissão.'
};

function minimoMesesPorSolicitacao(numero) {
  if (numero <= 1) return 12;
  if (numero === 2) return 9;
  return 6;
}

/** Estima a quantidade de meses completos entre admissão e desligamento. */
function contarMesesComMinimoDe15Dias(dataAdmissao, dataDesligamento) {
  if (!dataAdmissao || !dataDesligamento || dataDesligamento < dataAdmissao) return 0;

  const [anoInicio, mesInicio, diaInicio] = dataAdmissao.split('-').map(Number);
  const [anoFim, mesFim, diaFim] = dataDesligamento.split('-').map(Number);
  const inicio = new Date(Date.UTC(anoInicio, mesInicio - 1, diaInicio));
  const fim = new Date(Date.UTC(anoFim, mesFim - 1, diaFim));

  let quantidade = 0;
  let ano = inicio.getUTCFullYear();
  let mes = inicio.getUTCMonth();
  const ultimoAno = fim.getUTCFullYear();
  const ultimoMes = fim.getUTCMonth();

  while (ano < ultimoAno || (ano === ultimoAno && mes <= ultimoMes)) {
    const inicioMes = Date.UTC(ano, mes, 1);
    const fimMes = Date.UTC(ano, mes + 1, 0);
    const inicioVinculo = Math.max(inicio.getTime(), inicioMes);
    const fimVinculo = Math.min(fim.getTime(), fimMes);
    const diasNoMes = Math.floor((fimVinculo - inicioVinculo) / 86400000) + 1;

    if (diasNoMes >= 15) quantidade += 1;

    mes += 1;
    if (mes === 12) {
      mes = 0;
      ano += 1;
    }
  }
  return quantidade;
}

export default function SeguroDesemprego() {
  const [formulario, setFormulario] = useState({
    salarioBruto: '',
    motivoDemissao: 'SEM_JUSTA_CAUSA',
    numeroDeSolicitacao: 1,
    trabalhoNoPeriodo: '',
    dataAdmissao: '',
    dataDesligamento: ''
  });
  const [resultado, setResultado] = useState(undefined);
  const [erro, setErro] = useState('');
  const [processando, setProcessando] = useState(false);

  const solicitacaoNum = Number(formulario.numeroDeSolicitacao);
  const mesesContrato = contarMesesComMinimoDe15Dias(formulario.dataAdmissao, formulario.dataDesligamento);
  const minimoExigido = minimoMesesPorSolicitacao(solicitacaoNum);

  function atualizarCampo(evento) {
    const { name, value } = evento.target;
    setFormulario((atual) => {
      const proximo = { ...atual, [name]: value };
      if (name === 'dataAdmissao' || name === 'dataDesligamento') {
        const novosMeses = contarMesesComMinimoDe15Dias(proximo.dataAdmissao, proximo.dataDesligamento);
        if (novosMeses > 0 && novosMeses > Number(proximo.trabalhoNoPeriodo || 0)) {
          proximo.trabalhoNoPeriodo = String(novosMeses);
        }
      }
      return proximo;
    });
  }

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    setResultado(undefined);

    const mesesInformados = Number(formulario.trabalhoNoPeriodo || 0);
    const mesesEfetivos = Math.max(mesesInformados, mesesContrato);

    const dados = {
      salarioBruto: Number(formulario.salarioBruto),
      motivoDemissao: formulario.motivoDemissao,
      numeroDeSolicitacao: solicitacaoNum,
      trabalhoNoPeriodo: mesesEfetivos,
      dataAdmissao: formulario.dataAdmissao,
      dataDesligamento: formulario.dataDesligamento
    };

    if (dados.salarioBruto <= 0) {
      setErro('Informe um salário bruto válido.');
      return;
    }
    if (!dados.dataAdmissao || !dados.dataDesligamento) {
      setErro('Informe as datas de admissão e desligamento.');
      return;
    }
    if (dados.dataDesligamento < dados.dataAdmissao) {
      setErro('A data de desligamento não pode ser anterior à admissão.');
      return;
    }
    if (mesesEfetivos < 0) {
      setErro('Informe os meses trabalhados corretamente.');
      return;
    }

    setProcessando(true);
    try {
      const resposta = await calcular('segurodesemprego', dados);
      setResultado(resposta);
    } catch (causa) {
      setErro(formatarErroApi(causa));
    } finally {
      setProcessando(false);
    }
  }

  return (
    <>
      <section className="card" aria-labelledby="seguro-heading">
        <div className="page-title">
          <h2 id="seguro-heading">Calculadora de Seguro-Desemprego</h2>
          <p>Estime o valor da parcela e a quantidade de parcelas do benefício.</p>
        </div>

        {erro && <div className="alert alert--danger" role="alert">⚠️ {erro}</div>}

        <form className="form" onSubmit={enviar}>
          <div className="form__row">
            <div className="form__group">
              <label className="form__label" htmlFor="salarioBruto">Salário Bruto (R$)</label>
              <input
                className="form__input"
                id="salarioBruto"
                name="salarioBruto"
                type="number"
                min="0.01"
                step="0.01"
                value={formulario.salarioBruto}
                onChange={atualizarCampo}
                required
              />
            </div>
            <div className="form__group">
              <label className="form__label" htmlFor="motivoDemissao">Motivo da rescisão</label>
              <select
                className="form__input"
                id="motivoDemissao"
                name="motivoDemissao"
                value={formulario.motivoDemissao}
                onChange={atualizarCampo}
              >
                <option value="SEM_JUSTA_CAUSA">Demissão sem justa causa</option>
                <option value="PEDIDO_DEMISSAO">Pedido de demissão</option>
                <option value="JUSTA_CAUSA">Demissão por justa causa</option>
                <option value="ACORDO_MUTUAL">Acordo entre empregado e empregador</option>
              </select>
            </div>
          </div>

          <div className="form__row">
            <div className="form__group">
              <label className="form__label" htmlFor="dataAdmissao">Data de admissão</label>
              <input
                className="form__input"
                id="dataAdmissao"
                name="dataAdmissao"
                type="date"
                value={formulario.dataAdmissao}
                onChange={atualizarCampo}
                required
              />
            </div>
            <div className="form__group">
              <label className="form__label" htmlFor="dataDesligamento">Data de desligamento</label>
              <input
                className="form__input"
                id="dataDesligamento"
                name="dataDesligamento"
                type="date"
                value={formulario.dataDesligamento}
                onChange={atualizarCampo}
                required
              />
            </div>
          </div>

          <div className="form__row">
            <div className="form__group">
              <label className="form__label" htmlFor="numeroDeSolicitacao">Número da solicitação</label>
              <select
                className="form__input"
                id="numeroDeSolicitacao"
                name="numeroDeSolicitacao"
                value={formulario.numeroDeSolicitacao}
                onChange={atualizarCampo}
              >
                <option value="1">1ª solicitação</option>
                <option value="2">2ª solicitação</option>
                <option value="3">3ª solicitação ou mais</option>
              </select>
            </div>
            <div className="form__group">
              <label className="form__label" htmlFor="trabalhoNoPeriodo">
                Meses trabalhados recentemente (incluindo empregos anteriores)
              </label>
              <input
                className="form__input"
                id="trabalhoNoPeriodo"
                name="trabalhoNoPeriodo"
                type="number"
                min={mesesContrato}
                max="120"
                placeholder={mesesContrato > 0 ? String(mesesContrato) : 'Ex.: 12'}
                value={formulario.trabalhoNoPeriodo}
                onChange={atualizarCampo}
              />
              <small className="form__hint">
                {DICA_POR_SOLICITACAO[solicitacaoNum]}
                {mesesContrato >= minimoExigido && (
                  <> Pelas datas informadas, você já completou {mesesContrato} meses neste emprego.</>
                )}
              </small>
            </div>
          </div>

          <div className="form__actions">
            <button className="btn btn--primary" type="submit" disabled={processando}>
              {processando ? 'Processando...' : 'Calcular Seguro-Desemprego'}
            </button>
          </div>
        </form>
      </section>

      {resultado && !resultado.elegivel && (
        <section className="card" aria-live="polite">
          <div className="alert alert--danger" role="status">
            {resultado.mensagem}
          </div>
        </section>
      )}

      {resultado && resultado.elegivel && (
        <section className="holerite" aria-live="polite">
          <header className="holerite__header">
            <div>
              <p className="holerite__eyebrow">Estimativa do benefício</p>
              <h2>Seguro-Desemprego</h2>
            </div>
            <span className="holerite__badge">
              {resultado.quantidade} {resultado.quantidade === 1 ? 'parcela' : 'parcelas'}
            </span>
          </header>

          <div className="holerite__resumo" aria-label="Resumo do seguro-desemprego">
            <article className="resumo-card">
              <span>Valor da parcela</span>
              <strong>{formatarMoeda(resultado.valor)}</strong>
            </article>
            <article className="resumo-card">
              <span>Quantidade de parcelas</span>
              <strong>{resultado.quantidade}x</strong>
            </article>
            <article className="resumo-card resumo-card--liquido">
              <span>Total estimado</span>
              <strong>{formatarMoeda((Number(resultado.valor) || 0) * (Number(resultado.quantidade) || 0))}</strong>
            </article>
          </div>
        </section>
      )}
    </>
  );
}
