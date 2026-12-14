import React, { useState } from 'react';
import { calcular, formatarErroApi } from '../api/calculos';
import { Holerite } from '../Holerite';

export default function Ferias() {
  const [formulario, setFormulario] = useState({
    salarioBruto: '',
    diasTrabalhados: 30
  });
  const [resultado, setResultado] = useState(null);
  const [erro, setErro] = useState('');
  const [processando, setProcessando] = useState(false);

  function atualizarCampo(evento) {
    const { name, value } = evento.target;
    setFormulario((atual) => ({ ...atual, [name]: value }));
  }

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    setResultado(null);

    const dados = {
      salarioBruto: Number(formulario.salarioBruto),
      diasTrabalhados: Number(formulario.diasTrabalhados)
    };

    if (dados.salarioBruto <= 0) {
      setErro('Informe um salário bruto válido.');
      return;
    }
    if (dados.diasTrabalhados < 1 || dados.diasTrabalhados > 30) {
      setErro('Informe os dias de férias entre 1 e 30.');
      return;
    }

    setProcessando(true);
    try {
      setResultado(await calcular('ferias', dados));
    } catch (causa) {
      setErro(formatarErroApi(causa));
    } finally {
      setProcessando(false);
    }
  }

  return (
    <>
      <section className="card" aria-labelledby="ferias-heading">
        <div className="page-title">
          <h2 id="ferias-heading">Calculadora de Férias</h2>
          <p>Simule o valor das férias com o adicional constitucional de 1/3 e descontos legais.</p>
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
              <label className="form__label" htmlFor="diasTrabalhados">Dias de férias</label>
              <input
                className="form__input"
                id="diasTrabalhados"
                name="diasTrabalhados"
                type="number"
                min="1"
                max="30"
                value={formulario.diasTrabalhados}
                onChange={atualizarCampo}
                required
              />
              <small className="form__hint">
                Informe entre 1 e 30 dias; o adicional de 1/3 é calculado automaticamente.
              </small>
            </div>
          </div>

          <div className="form__actions">
            <button className="btn btn--primary" type="submit" disabled={processando}>
              {processando ? 'Processando...' : 'Gerar Holerite'}
            </button>
          </div>
        </form>
      </section>

      {resultado && <Holerite calculo={resultado} titulo="Férias" tipo="ferias" />}
    </>
  );
}
