import React from 'react';
import { formatarMoeda } from './formatters';

export function Holerite({ calculo, titulo, tipo }) {
  const salarioBruto = Number(calculo.salarioBruto) || 0;
  const acrescimoFerias = Number(calculo.acrecinoferias) || 0;
  const inss = Number(calculo.DescontoInss) || 0;
  const valeTransporte = Number(calculo.descontoConducao) || 0;
  const irrf = Number(calculo.descontoIRRF) || 0;
  const totalVencimentos = salarioBruto + acrescimoFerias;
  const totalDescontos = Number(calculo.descontoTotal) || 0;
  const linhas = [
    salarioBruto > 0 && ['Salário / Proventos Base', salarioBruto, 0],
    acrescimoFerias > 0 && ['Acréscimo 1/3 de férias', acrescimoFerias, 0],
    inss > 0 && ['Contribuição ao INSS', 0, inss],
    valeTransporte > 0 && ['Vale-transporte', 0, valeTransporte],
    (irrf > 0 || tipo === 'decinoTeceiro') && ['IRRF', 0, irrf]
  ].filter(Boolean);

  return (
    <section className="holerite" aria-live="polite">
      <header className="holerite__header">
        <h2>Recibo de Pagamento</h2>
        <span className="holerite__badge">{titulo}</span>
      </header>
      <div className="holerite__table-wrapper">
        <table className="holerite__table">
          <thead>
            <tr><th>Descrição</th><th className="text-right">Vencimentos</th><th className="text-right">Descontos</th></tr>
          </thead>
          <tbody>
            {linhas.map(([descricao, provento, desconto]) => (
              <tr key={descricao}>
                <td>{descricao}</td>
                <td className={`text-right ${provento > 0 ? 'text-success' : ''}`}>{provento > 0 ? formatarMoeda(provento) : '-'}</td>
                <td className={`text-right ${desconto > 0 ? 'text-danger' : ''}`}>{desconto > 0 || descricao === 'IRRF' ? formatarMoeda(desconto) : '-'}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr><td><strong>Totais</strong></td><td className="text-right text-success">{formatarMoeda(totalVencimentos)}</td><td className="text-right text-danger">{formatarMoeda(totalDescontos)}</td></tr>
            <tr className="holerite__liquido"><td colSpan="2"><strong>Valor líquido a receber →</strong></td><td className="text-right"><strong>{formatarMoeda(calculo.salarioLiquido)}</strong></td></tr>
          </tfoot>
        </table>
      </div>
    </section>
  );
}
