import React from 'react';
import { formatarMoeda } from './formatters';

const valorNumerico = (valor) => Number(valor) || 0;

/**
 * Monta as linhas de proventos de acordo com o tipo de cálculo exibido.
 * Na rescisão, cada verba é detalhada separadamente; nos demais, exibe o provento base.
 */
function montarLinhasVencimentos(calculo, tipo) {
  if (tipo === 'rescisao') {
    return [
      ['Saldo de salário', valorNumerico(calculo.saldoSalario)],
      ['13º salário proporcional', valorNumerico(calculo.decimoTerceiro)],
      ['Férias vencidas + adicional de 33,33%', valorNumerico(calculo.acrescimoFerias)],
      ['Aviso-prévio indenizado', valorNumerico(calculo.avisoIndenizado)],
      ['Férias proporcionais + adicional de 33,33%', valorNumerico(calculo.feriasPopocional)]
    ];
  }

  if (tipo === 'ferias') {
    return [
      ['Férias proporcionais aos dias', valorNumerico(calculo.salarioBruto)],
      ['Adicional de 1/3 constitucional', valorNumerico(calculo.acrescimoFerias)]
    ];
  }

  if (tipo === 'decimoTerceiro') {
    return [['13º salário proporcional', valorNumerico(calculo.salarioBruto)]];
  }

  return [['Salário / proventos base', valorNumerico(calculo.salarioBruto)]];
}

/** Monta as linhas padrão de descontos legais e benefícios do contracheque. */
function montarLinhasDescontos(calculo, tipo) {
  const linhas = [['Contribuição ao INSS', valorNumerico(calculo.descontoInss)]];
  if (tipo === 'salarioLiquido') {
    linhas.push(['Vale-transporte', valorNumerico(calculo.descontoValeTransporte)]);
  }
  linhas.push(['IRRF', valorNumerico(calculo.descontoIrrf)]);
  return linhas;
}

/** Exibe o demonstrativo de cálculo (contracheque) com proventos, descontos e FGTS. */
export function Holerite({ calculo, titulo, tipo }) {
  const salarioBruto = valorNumerico(calculo.salarioBruto);
  const acrescimoFerias = valorNumerico(calculo.acrescimoFerias);
  // Nas férias, o adicional de 1/3 vem separado de salarioBruto; nos demais, já compõe o bruto.
  const totalVencimentos = salarioBruto + (tipo === 'ferias' ? acrescimoFerias : 0);
  const totalDescontos = valorNumerico(calculo.descontoTotal);
  const salarioLiquido = valorNumerico(calculo.salarioLiquido);

  const linhasVencimentos = montarLinhasVencimentos(calculo, tipo);
  const linhasDescontos = montarLinhasDescontos(calculo, tipo);

  const depositoFgts = valorNumerico(calculo.depositoFgts);
  const saldoFgts = valorNumerico(calculo.saldoFgts);
  const multaFgts = valorNumerico(calculo.multaFgts);
  const totalFgtsRescisao = valorNumerico(calculo.totalFgtsRescisao);

  return (
    <section className="holerite" aria-live="polite">
      <header className="holerite__header">
        <div>
          <p className="holerite__eyebrow">Demonstrativo de cálculo</p>
          <h2>Contracheque</h2>
        </div>
        <span className="holerite__badge">{titulo}</span>
      </header>

      <div className="holerite__resumo" aria-label="Resumo do pagamento">
        <article className="resumo-card">
          <span>Total de proventos</span>
          <strong>{formatarMoeda(totalVencimentos)}</strong>
        </article>
        <article className="resumo-card resumo-card--desconto">
          <span>Total de descontos</span>
          <strong>{formatarMoeda(totalDescontos)}</strong>
        </article>
        <article className="resumo-card resumo-card--liquido">
          <span>Líquido a receber</span>
          <strong>{formatarMoeda(salarioLiquido)}</strong>
        </article>
      </div>

      <div className="holerite__table-wrapper">
        <table className="holerite__table">
          <thead>
            <tr>
              <th scope="col">Descrição</th>
              <th scope="col" className="text-right">Proventos</th>
              <th scope="col" className="text-right">Descontos</th>
            </tr>
          </thead>
          <tbody>
            {linhasVencimentos.map(([descricao, valor]) => (
              <tr key={descricao}>
                <td>{descricao}</td>
                <td className="text-right text-success">{valor > 0 ? formatarMoeda(valor) : '-'}</td>
                <td className="text-right">-</td>
              </tr>
            ))}
            {linhasDescontos.map(([descricao, valor]) => (
              <tr key={descricao}>
                <td>{descricao}</td>
                <td className="text-right">-</td>
                <td className="text-right text-danger">{valor > 0 ? formatarMoeda(valor) : '-'}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <th scope="row">Totais</th>
              <td className="text-right text-success">{formatarMoeda(totalVencimentos)}</td>
              <td className="text-right text-danger">{formatarMoeda(totalDescontos)}</td>
            </tr>
          </tfoot>
        </table>
      </div>

      <section className="holerite__fgts" aria-labelledby="fgts-title">
        <div className="holerite__fgts-heading">
          <div>
            <p className="holerite__eyebrow">Informação do empregador</p>
            <h3 id="fgts-title">FGTS</h3>
          </div>
          <span className="holerite__fgts-note">Depósito estimado do empregador (8%); não é descontado do líquido</span>
        </div>
        <div className="fgts-grid">
          <div className="fgts-item">
            <span>Depósito estimado neste cálculo</span>
            <strong>{formatarMoeda(depositoFgts)}</strong>
          </div>
          {tipo === 'rescisao' && (
            <>
              <div className="fgts-item">
                <span>Saldo informado</span>
                <strong>{formatarMoeda(saldoFgts)}</strong>
              </div>
              <div className="fgts-item">
                <span>Multa rescisória estimada</span>
                <strong>{formatarMoeda(multaFgts)}</strong>
              </div>
              <div className="fgts-item fgts-item--total">
                <span>Saldo estimado após depósito e multa</span>
                <strong>{formatarMoeda(totalFgtsRescisao)}</strong>
              </div>
            </>
          )}
        </div>
        {tipo === 'rescisao' && (
          <p className="holerite__disclaimer">
            Estimativa baseada no saldo informado e nas verbas consideradas neste cálculo; não
            considera correção monetária nem saques anteriores para compor a base da multa.
            Confirme o saldo e as regras aplicáveis junto à Caixa ou ao contador responsável.
          </p>
        )}
      </section>
    </section>
  );
}
