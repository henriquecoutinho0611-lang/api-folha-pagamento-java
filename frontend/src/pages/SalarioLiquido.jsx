import React, { useState } from 'react';
import { calcular, formatarErroApi } from '../api/calculos';
import { Holerite } from '../Holerite';

export default function SalarioLiquido() {
  const [formulario, setFormulario] = useState({
    salarioBruto: '',
    diasTrabalhados: 30,
    descontarValeTransporte: false
  });
  const [resultado, setResultado] = useState(null);
  const [erro, setErro] = useState('');
  const [processando, setProcessando] = useState(false);

  function atualizarCampo(evento) {
    const { name, value } = evento.target;
    setFormulario((atual) => ({
      ...atual,
      [name]: name === 'descontarValeTransporte' ? value === 'true' : value
    }));
  }

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    setResultado(null);

    const dados = {
      salarioBruto: Number(formulario.salarioBruto),
      descontarValeTransporte: formulario.descontarValeTransporte,
      diasTrabalhados: Number(formulario.diasTrabalhados)
    };

    if (dados.salarioBruto <= 0) {
      setErro('Informe um salário bruto válido.');
      return;
    }
    if (dados.diasTrabalhados < 1 || dados.diasTrabalhados > 30) {
      setErro('Informe os dias trabalhados entre 1 e 30.');
      return;
    }

    setProcessando(true);
    try {
      setResultado(await calcular('salarioLiquido', dados));
    } catch (causa) {
      setErro(formatarErroApi(causa));
    } finally {
      setProcessando(false);
    }
  }

  return (
    <>
      <section className="card" aria-labelledby="salario-heading">
        <div className="page-title">
          <h2 id="salario-heading">Calculadora de Salário Líquido</h2>
          <p>Informe o salário bruto, os dias trabalhados e se há desconto de vale-transporte.</p>
        </div>

        {erro && <div className="alert alert--danger" role="alert">⚠️ {erro}</div>}

        <form className="form" onSubmit={enviar}>
          <div className="form__row form__row--3">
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
              <label className="form__label" htmlFor="diasTrabalhados">Dias trabalhados</label>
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
            </div>
            <div className="form__group">
              <label className="form__label" htmlFor="descontarValeTransporte">Descontar vale-transporte?</label>
              <select
                className="form__input"
                id="descontarValeTransporte"
                name="descontarValeTransporte"
                value={String(formulario.descontarValeTransporte)}
                onChange={atualizarCampo}
              >
                <option value="false">Não</option>
                <option value="true">Sim</option>
              </select>
            </div>
          </div>

          <div className="form__actions">
            <button className="btn btn--primary" type="submit" disabled={processando}>
              {processando ? 'Processando...' : 'Gerar Holerite'}
            </button>
          </div>
        </form>
      </section>

      {resultado && <Holerite calculo={resultado} titulo="Salário Líquido" tipo="salarioLiquido" />}
    </>
  );
}
