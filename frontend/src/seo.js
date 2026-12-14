export const SEO_POR_ROTA = {
  '/': {
    title: 'Calculadora Trabalhista Online: Salário, Férias, Rescisão e Seguro-Desemprego',
    description:
      'Use a calculadora trabalhista para simular salário líquido, 13º salário, férias, rescisão CLT e seguro-desemprego gratuitamente.',
    canonical: 'https://calculadoratrabalhista.dev.br/'
  },
  '/calculadora-salario-liquido': {
    title: 'Calculadora de Salário Líquido | Calculadora Trabalhista',
    description:
      'Simule seu salário líquido mensal com detalhamento de INSS, IRRF, vale-transporte e depósito de FGTS.',
    canonical: 'https://calculadoratrabalhista.dev.br/calculadora-salario-liquido'
  },
  '/calculadora-ferias': {
    title: 'Calculadora de Férias + 1/3 | Calculadora Trabalhista',
    description:
      'Calcule o valor das férias proporcionais ou integrais com adicional constitucional de 1/3, INSS e IRRF.',
    canonical: 'https://calculadoratrabalhista.dev.br/calculadora-ferias'
  },
  '/calculadora-decimo-terceiro': {
    title: 'Calculadora de 13º Salário | Calculadora Trabalhista',
    description:
      'Estime o 13º salário proporcional aos meses trabalhados no ano com descontos de INSS, IRRF e FGTS.',
    canonical: 'https://calculadoratrabalhistas.dev.br/calculadora-decimo-terceiro'.replace('trabalhistas', 'trabalhista')
  },
  '/calculadora-rescisao-trabalhista': {
    title: 'Calculadora de Rescisão Trabalhista CLT | Calculadora Trabalhista',
    description:
      'Simule verbas rescisórias CLT: saldo de salário, férias, 13º proporcional, aviso-prévio e multa do FGTS.',
    canonical: 'https://calculadoratrabalhista.dev.br/calculadora-rescisao-trabalhista'
  },
  '/calculadora-seguro-desemprego': {
    title: 'Calculadora de Seguro-Desemprego | Calculadora Trabalhista',
    description:
      'Verifique se você tem direito ao seguro-desemprego, a quantidade de parcelas e o valor estimado do benefício.',
    canonical: 'https://calculadoratrabalhista.dev.br/calculadora-seguro-desemprego'
  }
};

function definirMeta(seletor, conteudo) {
  const elemento = document.querySelector(seletor);
  if (elemento) {
    elemento.setAttribute('content', conteudo);
  }
}

/** Atualiza título, description, canonical e Open Graph/Twitter ao trocar de rota. */
export function atualizarSeo(pathname) {
  const meta = SEO_POR_ROTA[pathname] || SEO_POR_ROTA['/'];
  document.title = meta.title;

  definirMeta('meta[name="description"]', meta.description);
  definirMeta('meta[property="og:url"]', meta.canonical);
  definirMeta('meta[property="og:title"]', meta.title);
  definirMeta('meta[property="og:description"]', meta.description);
  definirMeta('meta[name="twitter:title"]', meta.title);
  definirMeta('meta[name="twitter:description"]', meta.description);

  const canonical = document.querySelector('link[rel="canonical"]');
  if (canonical) {
    canonical.setAttribute('href', meta.canonical);
  }
}
