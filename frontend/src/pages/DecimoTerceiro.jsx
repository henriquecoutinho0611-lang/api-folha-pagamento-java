import React, { useState } from 'react';
import { calcular, formatarErroApi } from '../api/calculos';
import { Holerite } from '../Holerite';

export default function DecimoTerceiro() {
  const [formulario, setFormulario] = useState({
    salarioBruto: '',
    mesesTrabalhados: 12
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
      mesesTrabalhados: Number(formulario.mesesTrabalhados)
    };

    if (dados.salarioBruto <= 0) {
      setErro('Informe um salário bruto válido.');
      return;
    }
    if (dados.mesesTrabalhados < 1 || dados.mesesTrabalhados > 12) {
      setErro('Informe os meses trabalhados entre 1 e 12.');
      return;
    }

    setProcessando(true);
    try {
      setResultado(await calcular('decimoTerceiro', dados));
    } catch (causa) {
      setErro(formatarErroApi(causa));
    } finally {
      setProcessando(false);
    }
  }

  return (
    <>
      <section className="card" aria-labelledby="decimo-heading">
        <div className="page-title">
          <h2 id="decimo-heading">Calculadora de 13º Salário</h2>
          <p>Estime o décimo terceiro salário proporcional aos meses trabalhados no ano.</p>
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
              <label className="form__label" htmlFor="mesesTrabalhados">Meses trabalhados</label>
              <input
                className="form__input"
                id="mesesTrabalhados"
                name="mesesTrabalhados"
                type="number"
                min="1"
                max="12"
                value={formulario.mesesTrabalhados}
                onChange={atualizarCampo}
                required
              />
              <small className="form__hint">Informe entre 1 e 12 meses trabalhados no ano.</small>
            </div>
          </div>

          <div className="form__actions">
            <button className="btn btn--primary" type="submit" disabled={processando}>
              {processando ? 'Processando...' : 'Gerar Holerite'}
            </button>
          </div>
        </form>
      </section>

      {resultado && <Holerite calculo={resultado} titulo="13º Salário" tipo="decimoTerceiro" />}
    </>
  );
}
