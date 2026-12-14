import React, { useEffect } from 'react';
import { Link, NavLink, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { atualizarSeo } from './seo';
import Home from './pages/Home';
import SalarioLiquido from './pages/SalarioLiquido';
import Ferias from './pages/Ferias';
import DecimoTerceiro from './pages/DecimoTerceiro';
import Rescisao from './pages/Rescisao';
import SeguroDesemprego from './pages/SeguroDesemprego';

const linksNavegacao = [
  { rota: '/calculadora-salario-liquido', nome: 'Salário Líquido' },
  { rota: '/calculadora-ferias', nome: 'Férias' },
  { rota: '/calculadora-decimo-terceiro', nome: '13º Salário' },
  { rota: '/calculadora-rescisao-trabalhista', nome: 'Rescisão' },
  { rota: '/calculadora-seguro-desemprego', nome: 'Seguro-Desemprego' }
];

export default function App() {
  const { pathname } = useLocation();
  const isHome = pathname === '/';

  useEffect(() => {
    atualizarSeo(pathname);
  }, [pathname]);

  return (
    <div className="app-container">
      <a className="skip-link" href="#conteudo-principal">Pular para o conteúdo</a>

      <header className="app-header">
        <h1>
          <Link to="/" className="app-header__brand">Calculadora Trabalhista</Link>
        </h1>
        <p>Simule Salário Líquido, 13º Salário, Férias, Rescisão e Seguro-Desemprego CLT</p>
      </header>

      <main className="app-main" id="conteudo-principal">
        {!isHome && (
          <nav className="subnav" aria-label="Navegação entre calculadoras">
            <Link to="/" className="back-link">← Voltar ao início</Link>
            <div className="subnav__links">
              {linksNavegacao.map((item) => (
                <NavLink
                  key={item.rota}
                  to={item.rota}
                  className={({ isActive }) => `subnav__link ${isActive ? 'subnav__link--active' : ''}`}
                >
                  {item.nome}
                </NavLink>
              ))}
            </div>
          </nav>
        )}

        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/calculadora-salario-liquido" element={<SalarioLiquido />} />
          <Route path="/calculadora-ferias" element={<Ferias />} />
          <Route path="/calculadora-decimo-terceiro" element={<DecimoTerceiro />} />
          <Route path="/calculadora-rescisao-trabalhista" element={<Rescisao />} />
          <Route path="/calculadora-seguro-desemprego" element={<SeguroDesemprego />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>

      <footer className="app-footer">
        <p>Desenvolvido por Henrique Coutinho — Todos os direitos reservados.</p>
      </footer>
    </div>
  );
}
