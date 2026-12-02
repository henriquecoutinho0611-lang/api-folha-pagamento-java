import React, { useState } from 'react';
import { calcular } from './api/calculos';
import { Holerite } from './Holerite';

const tiposCalculo = [
  { id: 'salarioLiquido', nome: 'Salário Líquido' },
  { id: 'decinoTeceiro', nome: '13º Salário' },
  { id: 'ferias', nome: 'Férias' }
];

const valoresIniciais = { salario: '', conducao: false, diasTrabalhados: 30, mesesTrabalhados: 12 };

export default function App() {
  const [tipo, setTipo] = useState(tiposCalculo[0]);
  const [formulario, setFormulario] = useState(valoresIniciais);
  const [resultado, setResultado] = useState(null);
  const [erro, setErro] = useState('');
  const [processando, setProcessando] = useState(false);

  function atualizarCampo(evento) {
    const { name, value } = evento.target;
    setFormulario((atual) => ({ ...atual, [name]: name === 'conducao' ? value === 'true' : value }));
  }

  function trocarTipo(novoTipo) {
    setTipo(novoTipo);
    setResultado(null);
    setErro('');
  }

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    setResultado(null);
    const dados = {
      salario: Number(formulario.salario),
      conducao: formulario.conducao,
      diasTrabalhados: Number(formulario.diasTrabalhados),
      mesesTrabalhados: Number(formulario.mesesTrabalhados),
      anosTrabalhados: 1
    };

    if (dados.salario <= 0 || dados.diasTrabalhados <= 0 || dados.mesesTrabalhados <= 0 || dados.mesesTrabalhados > 12) {
      setErro('Informe salário, dias e meses com valores válidos.');
      return;
    }

    setProcessando(true);
    try {
      setResultado(await calcular(tipo.id, dados));
    } catch (causa) {
      setErro(causa.message === 'Failed to fetch' ? 'O servidor Java está desligado ou o endereço da API está errado.' : causa.message);
    } finally {
      setProcessando(false);
    }
  }

  return (
    <div className="app-container">
      <header className="app-header"><h1>Sistema RH</h1><p>Módulo de Cálculos Trabalhistas</p></header>
      <main className="app-main">
        <nav className="tabs" aria-label="Tipo de cálculo">
          {tiposCalculo.map((item) => <button key={item.id} type="button" className={`tabs__btn ${tipo.id === item.id ? 'tabs__btn--active' : ''}`} onClick={() => trocarTipo(item)}>{item.nome}</button>)}
        </nav>
        <section className="card">
          {erro && <div className="alert alert--danger" role="alert">⚠️ {erro}</div>}
          <form className="form" onSubmit={enviar}>
            <div className="form__row">
              <div className="form__group"><label className="form__label" htmlFor="salario">Salário Bruto (R$)</label><input className="form__input" id="salario" name="salario" type="number" min="0.01" step="0.01" value={formulario.salario} onChange={atualizarCampo} required /></div>
              <div className="form__group"><label className="form__label" htmlFor="conducao">Descontar vale-transporte?</label><select className="form__input" id="conducao" name="conducao" value={String(formulario.conducao)} onChange={atualizarCampo}><option value="false">Não</option><option value="true">Sim</option></select></div>
            </div>
            <div className="form__row">
              <div className="form__group"><label className="form__label" htmlFor="diasTrabalhados">Dias trabalhados</label><input className="form__input" id="diasTrabalhados" name="diasTrabalhados" type="number" min="1" value={formulario.diasTrabalhados} onChange={atualizarCampo} required /></div>
              <div className="form__group"><label className="form__label" htmlFor="mesesTrabalhados">Meses trabalhados</label><input className="form__input" id="mesesTrabalhados" name="mesesTrabalhados" type="number" min="1" max="12" value={formulario.mesesTrabalhados} onChange={atualizarCampo} required /></div>
            </div>
            <div className="form__actions"><button className="btn btn--primary" type="submit" disabled={processando}>{processando ? 'Processando...' : 'Gerar Holerite'}</button></div>
          </form>
        </section>
        {resultado && <Holerite calculo={resultado} titulo={tipo.nome} tipo={tipo.id} />}
      </main>
    </div>
  );
}
