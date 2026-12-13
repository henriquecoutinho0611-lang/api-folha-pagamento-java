import React, {useState} from 'react';
import {calcular} from './api/calculos';
import {Holerite} from './Holerite';

const tiposCalculo = [
    {id: 'salarioLiquido', nome: 'Salário Líquido'},
    {id: 'decimoTerceiro', nome: '13º Salário'},
    {id: 'ferias', nome: 'Férias'},
    {id: 'rescisao', nome: 'Rescisão'}
];

const valoresIniciais = {
    salarioBruto: '',
    descontarValeTransporte: false,
    diasTrabalhados: 30,
    mesesTrabalhados: 12,
    saldoFgts: 0,
    motivoDenisao: 'SEM_JUSTA_CAUSA',
    feriasVencidas: false,
    dataAdmissao: '',
    dataDesligamento: ''
};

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

/** Valida os campos do formulário antes do envio à API e retorna mensagem de erro ou null. */
function validarFormulario(tipoId, dados) {
    if (dados.salarioBruto <= 0) {
        return 'Informe um salário bruto válido.';
    }

    if (tipoId === 'ferias') {
        if (dados.diasTrabalhados < 1 || dados.diasTrabalhados > 30) {
            return 'Informe os dias de férias entre 1 e 30.';
        }
        return null;
    }

    if (tipoId === 'decimoTerceiro') {
        if (dados.mesesTrabalhados < 1 || dados.mesesTrabalhados > 12) {
            return 'Informe os meses trabalhados entre 1 e 12.';
        }
        return null;
    }

    if (tipoId === 'salarioLiquido' && (dados.diasTrabalhados < 1 || dados.diasTrabalhados > 30)) {
        return 'Informe os dias trabalhados entre 1 e 30.';
    }

    if (tipoId === 'rescisao') {
        if (!dados.dataAdmissao || !dados.dataDesligamento) {
            return 'Informe as datas de admissão e desligamento.';
        }
        if (dados.dataDesligamento < dados.dataAdmissao) {
            return 'A data de desligamento não pode ser anterior à admissão.';
        }
        if (dados.feriasVencidas && !completouUmAno(dados.dataAdmissao, dados.dataDesligamento)) {
            return 'Férias vencidas só podem ser informadas após completar 12 meses de contrato.';
        }
    }

    return null;
}

export default function App() {
    const [tipo, setTipo] = useState(tiposCalculo[0]);
    const [formulario, setFormulario] = useState(valoresIniciais);
    const [resultado, setResultado] = useState(null);
    const [erro, setErro] = useState('');
    const [processando, setProcessando] = useState(false);

    const possuiUmAnoContrato = completouUmAno(formulario.dataAdmissao, formulario.dataDesligamento);

    function atualizarCampo(evento) {
        const {name, value} = evento.target;
        const isBooleano = name === 'descontarValeTransporte' || name === 'feriasVencidas';

        setFormulario((atual) => ({
            ...atual,
            [name]: isBooleano ? value === 'true' : value
        }));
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
            salarioBruto: Number(formulario.salarioBruto),
            descontarValeTransporte: formulario.descontarValeTransporte,
            diasTrabalhados: Number(formulario.diasTrabalhados),
            mesesTrabalhados: Number(formulario.mesesTrabalhados),
            saldoFgts: Number(formulario.saldoFgts),
            motivoDenisao: formulario.motivoDenisao,
            feriasVencidas: formulario.feriasVencidas
        };

        if (tipo.id === 'rescisao') {
            dados.dataAdmissao = formulario.dataAdmissao;
            dados.dataDesligamento = formulario.dataDesligamento;
        }

        const erroValidacao = validarFormulario(tipo.id, dados);
        if (erroValidacao) {
            setErro(erroValidacao);
            return;
        }

        setProcessando(true);
        try {
            setResultado(await calcular(tipo.id, dados));
        } catch (causa) {
            const mensagem = causa.message === 'Failed to fetch'
                ? 'O servidor Java está desligado ou o endereço da API está errado.'
                : causa.message;
            setErro(mensagem);
        } finally {
            setProcessando(false);
        }
    }

    return (
        <div className="app-container">
            <header className="app-header">
                <h1>Calculadora Trabalhista</h1>
                <p>Simule Salário Líquido, 13º Salário, Férias e Rescisão CLT</p>
            </header>

            <main className="app-main">
                <nav className="tabs" aria-label="Tipo de cálculo">
                    {tiposCalculo.map((item) => (
                        <button
                            key={item.id}
                            type="button"
                            className={`tabs__btn ${tipo.id === item.id ? 'tabs__btn--active' : ''}`}
                            onClick={() => trocarTipo(item)}
                        >
                            {item.nome}
                        </button>
                    ))}
                </nav>

                <section className="card">
                    {erro && <div className="alert alert--danger" role="alert">⚠️ {erro}</div>}

                    <form className="form" onSubmit={enviar}>
                        {/* Cada aba agrupa os campos em linhas equilibradas (2 ou 3 colunas) */}
                        {tipo.id === 'salarioLiquido' && (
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
                                    <label className="form__label" htmlFor="descontarValeTransporte">Descontar
                                        vale-transporte?</label>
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
                        )}

                        {tipo.id === 'decimoTerceiro' && (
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
                        )}

                        {tipo.id === 'ferias' && (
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
                                    <small className="form__hint">Informe entre 1 e 30 dias; o adicional de 1/3 é
                                        calculado automaticamente.</small>
                                </div>
                            </div>
                        )}

                        {tipo.id === 'rescisao' && (
                            <>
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
                                        <label className="form__label" htmlFor="dataDesligamento">Data de
                                            desligamento</label>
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
                                        <label className="form__label" htmlFor="motivoDenisao">Motivo da
                                            rescisão</label>
                                        <select
                                            className="form__input"
                                            id="motivoDenisao"
                                            name="motivoDenisao"
                                            value={formulario.motivoDenisao}
                                            onChange={atualizarCampo}
                                        >
                                            <option value="SEM_JUSTA_CAUSA">Demissão sem justa causa</option>
                                            <option value="PEDIDO_DEMISSAO">Pedido de demissão</option>
                                            <option value="JUSTA_CAUSA">Demissão por justa causa</option>
                                            <option value="ACORDO_MUTUAL">Acordo entre empregado e empregador</option>
                                        </select>
                                    </div>
                                    <div className="form__group">
                                        <label className="form__label" htmlFor="feriasVencidas">Possui férias
                                            vencidas?</label>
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
                                            <small className="form__hint">Férias vencidas só são possíveis após
                                                completar 12 meses de contrato.</small>
                                        )}
                                    </div>
                                </div>
                            </>
                        )}

                        <div className="form__actions">
                            <button className="btn btn--primary" type="submit" disabled={processando}>
                                {processando ? 'Processando...' : 'Gerar Holerite'}
                            </button>
                        </div>
                    </form>
                </section>

                {resultado && <Holerite calculo={resultado} titulo={tipo.nome} tipo={tipo.id}/>}
            </main>

            <footer className="app-footer">
                <p>
                    Desenvolvido por Henrique Coutinho — Todos os direitos reservados.
                </p>
            </footer>
        </div>

    );
}
