import React, { useState } from 'react';
import { calcular, formatarErroApi } from '../api/calculos';
import { Holerite } from '../Holerite';

/**
 * Verifica se o colaborador completou ao menos 12 meses de contrato entre
 * a data de admissão e a data de desligamento (tratando anos bissextos).
 */
function completouUmAno(dataAdmissao, dataDesligamento) {
  if (!dataAdmissao || !dataDesligamento) return false;

  const [ano, mes, dia] = dataAdmissao.split('-').map(Number);
  const anoAniversario = ano + 1;
  const ultimoDiaDoMes = new Date(Date.UTC(anoAniversario, mes, 0)).getUTCDate();
  const diaAniversario = Math.min(dia, ultimoDiaDoMes);
  const aniversario = `${anoAniversario}-${String(mes).padStart(2, '0')}-${String(diaAniversario).padStart(2, '0')}`;
  return dataDesligamento >= aniversario;
}

export default function Rescisao() {
  const [formulario, setFormulario] = useState({
    salarioBruto: '',
    saldoFgts: 0,
    motivoDemissao: 'SEM_JUSTA_CAUSA',
    feriasVencidas: false,
    dataAdmissao: '',
    dataDesligamento: ''
  });
  const [resultado, setResultado] = useState(null);
  const [erro, setErro] = useState('');
  const [processando, setProcessando] = useState(false);

  const possuiUmAnoContrato = completouUmAno(formulario.dataAdmissao, formulario.dataDesligamento);

  function atualizarCampo(evento) {
    const { name, value } = evento.target;
    setFormulario((atual) => ({
      ...atual,
      [name]: name === 'feriasVencidas' ? value === 'true' : value
    }));
  }

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    setResultado(null);

    const dados = {
      salarioBruto: Number(formulario.salarioBruto),
      saldoFgts: Number(formulario.saldoFgts),
      motivoDemissao: formulario.motivoDemissao,
      feriasVencidas: formulario.feriasVencidas,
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
    if (dados.feriasVencidas && !completouUmAno(dados.dataAdmissao, dados.dataDesligamento)) {
      setErro('Férias vencidas só podem ser informadas após completar 12 meses de contrato.');
      return;
    }

    setProcessando(true);
    try {
      setResultado(await calcular('rescisao', dados));
    } catch (causa) {
      setErro(formatarErroApi(causa));
    } finally {
      setProcessando(false);
    }
  }

  return (
    <>
      <section className="card" aria-labelledby="rescisao-heading">
        <div className="page-title">
          <h2 id="rescisao-heading">Calculadora de Rescisão Trabalhista</h2>
          <p>Simule as verbas rescisórias, descontos e estimativa de multa do FGTS.</p>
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
              <label className="form__label" htmlFor="saldoFgts">Saldo do FGTS (R$)</label>
              <input
                className="form__input"
                id="saldoFgts"
                name="saldoFgts"
                type="number"
                min="0"
                step="0.01"
                value={formulario.saldoFgts}
                onChange={atualizarCampo}
                required
              />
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
            <div className="form__group">
              <label className="form__label" htmlFor="feriasVencidas">Possui férias vencidas?</label>
              <select
                className="form__input"
                id="feriasVencidas"
                name="feriasVencidas"
                value={String(formulario.feriasVencidas)}
                onChange={atualizarCampo}
              >
                <option value="false">Não</option>
                <option value="true" disabled={!possuiUmAnoContrato}>Sim</option>
              </select>
              {!possuiUmAnoContrato && (
                <small className="form__hint">
                  Férias vencidas só são possíveis após completar 12 meses de contrato.
                </small>
              )}
            </div>
          </div>

          <div className="form__actions">
            <button className="btn btn--primary" type="submit" disabled={processando}>
              {processando ? 'Processando...' : 'Gerar Holerite'}
            </button>
          </div>
        </form>
      </section>

      {resultado && <Holerite calculo={resultado} titulo="Rescisão" tipo="rescisao" />}
    </>
  );
}
