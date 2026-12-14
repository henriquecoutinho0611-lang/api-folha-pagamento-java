import React from 'react';
import { Link } from 'react-router-dom';
import imgSalarioLiquido from '../assets/card-salario-liquido.svg';
import imgFerias from '../assets/card-ferias.svg';
import imgDecimoTerceiro from '../assets/card-decimo-terceiro.svg';
import imgRescisao from '../assets/card-rescisao.svg';
import imgSeguroDesemprego from '../assets/card-seguro-desemprego.svg';

const calculadoras = [
  {
    rota: '/calculadora-salario-liquido',
    titulo: 'Salário Líquido',
    descricao: 'Estime o valor líquido mensal com descontos de INSS, IRRF, vale-transporte e depósito de FGTS.',
    imagem: imgSalarioLiquido,
    alt: 'Ilustração de contracheque e cálculo de salário líquido'
  },
  {
    rota: '/calculadora-ferias',
    titulo: 'Férias',
    descricao: 'Calcule férias integrais ou proporcionais aos dias com o adicional constitucional de 1/3.',
    imagem: imgFerias,
    alt: 'Ilustração de calendário de férias trabalhistas'
  },
  {
    rota: '/calculadora-decimo-terceiro',
    titulo: '13º Salário',
    descricao: 'Simule o décimo terceiro salário proporcional aos meses trabalhados no ano com descontos legais.',
    imagem: imgDecimoTerceiro,
    alt: 'Ilustração de gráfico e 13º salário proporcional'
  },
  {
    rota: '/calculadora-rescisao-trabalhista',
    titulo: 'Rescisão Trabalhista',
    descricao: 'Calcule saldo de salário, férias, 13º proporcional, aviso-prévio e multa rescisória do FGTS.',
    imagem: imgRescisao,
    alt: 'Ilustração de contrato e cálculo de rescisão trabalhista'
  },
  {
    rota: '/calculadora-seguro-desemprego',
    titulo: 'Seguro-Desemprego',
    descricao: 'Consulte se há direito ao benefício, a quantidade de parcelas e o valor estimado de cada parcela.',
    imagem: imgSeguroDesemprego,
    alt: 'Ilustração de proteção financeira e seguro-desemprego'
  }
];

export default function Home() {
  return (
    <section aria-labelledby="home-heading">
      <div className="home-intro">
        <h2 id="home-heading">Escolha o cálculo que deseja simular</h2>
        <p>Selecione uma das calculadoras abaixo para abrir o simulador completo.</p>
      </div>

      <div className="calc-grid">
        {calculadoras.map((item) => (
          <Link key={item.rota} to={item.rota} className="calc-card">
            <img className="calc-card__img" src={item.imagem} alt={item.alt} width="76" height="76" />
            <div className="calc-card__body">
              <h3>{item.titulo}</h3>
              <p>{item.descricao}</p>
              <span className="calc-card__cta">Simular cálculo →</span>
            </div>
          </Link>
        ))}
      </div>
    </section>
  );
}
