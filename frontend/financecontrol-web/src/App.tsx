
import { useEffect, useState } from "react";

import {
  LayoutDashboard,
  Wallet,
  ArrowLeftRight,
  Tags,
  TrendingUp,
  ChartNoAxesCombined,
  Settings,
  Bell,
  Search,
  Plus,
  ArrowUpRight,
  ArrowDownRight,
  CircleDollarSign,
  CreditCard,
  PiggyBank,
  CalendarDays,
  ChevronDown,
  X,
  Save,
} from "lucide-react";

import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell,
} from "recharts";

import { obterDashboard } from "./services/dashboardService";
import { listarTransacoes, cadastrarTransacao } from "./services/transacaoService";
import { listarContas } from "./services/contaService";
import { listarCategorias } from "./services/categoriaService";
import ContasPage from "./pages/ContasPage";

import type { DashboardResumo } from "./types/dashboard";
import type { Transacao } from "./types/transacao";
import type { Conta } from "./types/conta";
import type { Categoria, TipoCategoria } from "./types/categoria";

import "./App.css";

const coresCategorias = [
  "#5267df",
  "#16a085",
  "#e9a23b",
  "#9b72cf",
  "#e16c6c",
  "#3498db",
  "#607d8b",
];

type TipoTransacao = "RECEITA" | "DESPESA";

interface FormularioTransacao {
  descricao: string;
  valor: string;
  data: string;
  tipoTransacao: TipoTransacao;
  contaId: string;
  categoriaId: string;
}

function obterDataAtual(): string {
  const hoje = new Date();
  const ano = hoje.getFullYear();
  const mes = String(hoje.getMonth() + 1).padStart(2, "0");
  const dia = String(hoje.getDate()).padStart(2, "0");

  return `${ano}-${mes}-${dia}`;
}

function criarFormularioInicial(): FormularioTransacao {
  return {
    descricao: "",
    valor: "",
    data: obterDataAtual(),
    tipoTransacao: "DESPESA",
    contaId: "",
    categoriaId: "",
  };
}

function moeda(valor: number) {
  return valor.toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
  });
}

function formatarData(data: string) {
  const [ano, mes, dia] = data.split("-").map(Number);

  return new Date(ano, mes - 1, dia).toLocaleDateString("pt-BR", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

function formatarMes(mes: string) {
  const [ano, numeroMes] = mes.split("-").map(Number);

  return new Date(ano, numeroMes - 1, 1)
    .toLocaleDateString("pt-BR", { month: "short" })
    .replace(".", "");
}

function App() {
  const [paginaAtiva, setPaginaAtiva] = useState<"dashboard" | "contas">("dashboard");
  const [dashboard, setDashboard] = useState<DashboardResumo | null>(null);
  const [transacoes, setTransacoes] = useState<Transacao[]>([]);
  const [contas, setContas] = useState<Conta[]>([]);
  const [categorias, setCategorias] = useState<Categoria[]>([]);

  const [carregando, setCarregando] = useState(true);
  const [carregandoTransacoes, setCarregandoTransacoes] = useState(true);
  const [erroDashboard, setErroDashboard] = useState(false);
  const [erroTransacoes, setErroTransacoes] = useState(false);

  const [modalAberto, setModalAberto] = useState(false);
  const [salvando, setSalvando] = useState(false);
  const [erroFormulario, setErroFormulario] = useState("");
  const [sucessoFormulario, setSucessoFormulario] = useState("");

  const [formulario, setFormulario] = useState<FormularioTransacao>(
    criarFormularioInicial
  );

  async function carregarDashboard() {
    try {
      setCarregando(true);
      setErroDashboard(false);

      const dados = await obterDashboard();
      setDashboard(dados);
    } catch (erro) {
      console.error("Erro ao carregar dashboard:", erro);
      setErroDashboard(true);
    } finally {
      setCarregando(false);
    }
  }

  async function carregarTransacoes() {
    try {
      setCarregandoTransacoes(true);
      setErroTransacoes(false);

      const dados = await listarTransacoes();

      const ordenadas = [...dados].sort(
        (a, b) =>
          new Date(b.data).getTime() - new Date(a.data).getTime()
      );

      setTransacoes(ordenadas);
    } catch (erro) {
      console.error("Erro ao carregar transações:", erro);
      setErroTransacoes(true);
    } finally {
      setCarregandoTransacoes(false);
    }
  }

  async function carregarDadosFormulario() {
    try {
      const [contasRetorno, categoriasRetorno] = await Promise.all([
        listarContas(),
        listarCategorias(),
      ]);

      setContas(contasRetorno.filter((conta) => conta.ativa));
      setCategorias(
        categoriasRetorno.filter((categoria) => categoria.ativa)
      );
    } catch (erro) {
      console.error("Erro ao carregar contas e categorias:", erro);
      setErroFormulario(
        "Não foi possível carregar as contas e categorias."
      );
    }
  }

  useEffect(() => {
    carregarDashboard();
    carregarTransacoes();
  }, []);

  const categoriasDisponiveis = categorias.filter(
    (categoria) =>
      categoria.tipoCategoria === formulario.tipoTransacao
  );

  const evolucao = (dashboard?.evolucaoMensal ?? []).map((item) => ({
    ...item,
    mes: formatarMes(item.mes),
  }));

  const despesas = (dashboard?.despesasPorCategoria ?? []).map(
    (item, index) => ({
      nome: item.categoria,
      valor: item.valor,
      cor: coresCategorias[index % coresCategorias.length],
    })
  );

  const transacoesRecentes = transacoes.slice(0, 5);

  function abrirModal() {
    setFormulario(criarFormularioInicial());
    setErroFormulario("");
    setSucessoFormulario("");
    setModalAberto(true);
    carregarDadosFormulario();
  }

  function fecharModal() {
    if (salvando) return;

    setModalAberto(false);
    setErroFormulario("");
    setSucessoFormulario("");
  }

  function atualizarCampo(
    campo: keyof FormularioTransacao,
    valor: string
  ) {
    setFormulario((anterior) => ({
      ...anterior,
      [campo]: valor,
      ...(campo === "tipoTransacao" ? { categoriaId: "" } : {}),
    }));

    setErroFormulario("");
  }

  async function salvarTransacao(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setErroFormulario("");
    setSucessoFormulario("");

    const valorNumerico = Number(
      formulario.valor.replace(",", ".")
    );

    if (!formulario.descricao.trim()) {
      setErroFormulario("Informe a descrição da transação.");
      return;
    }

    if (!Number.isFinite(valorNumerico) || valorNumerico <= 0) {
      setErroFormulario("Informe um valor maior que zero.");
      return;
    }

    if (!formulario.data) {
      setErroFormulario("Informe a data da transação.");
      return;
    }

    if (!formulario.contaId) {
      setErroFormulario("Selecione uma conta.");
      return;
    }

    if (!formulario.categoriaId) {
      setErroFormulario("Selecione uma categoria.");
      return;
    }

    try {
      setSalvando(true);

      await cadastrarTransacao({
        descricao: formulario.descricao.trim(),
        valor: valorNumerico,
        data: formulario.data,
        tipoTransacao: formulario.tipoTransacao,
        contaId: Number(formulario.contaId),
        categoriaId: Number(formulario.categoriaId),
      });

      setSucessoFormulario("Transação cadastrada com sucesso!");
      setFormulario(criarFormularioInicial());

      await Promise.all([
        carregarDashboard(),
        carregarTransacoes(),
      ]);

      setTimeout(() => {
        setModalAberto(false);
        setSucessoFormulario("");
      }, 900);
    } catch (erro: any) {
      console.error("Erro ao cadastrar transação:", erro);

      const mensagem =
        erro.response?.data?.mensagem ??
        erro.response?.data?.message ??
        "Não foi possível cadastrar a transação.";

      setErroFormulario(mensagem);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <div className="app-container">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon">
            <CircleDollarSign size={27} />
          </div>

          <div>
            <h2>FinanceControl</h2>
            <span>GESTÃO FINANCEIRA</span>
          </div>
        </div>

        <div className="menu-label">MENU PRINCIPAL</div>

        <nav className="navigation">
          <a
            className={`nav-item ${paginaAtiva === "dashboard" ? "active" : ""}`}
            href="#"
            onClick={(event) => { event.preventDefault(); setPaginaAtiva("dashboard"); }}
          >
            <LayoutDashboard size={20} />
            Dashboard
          </a>

          <a
            className={`nav-item ${paginaAtiva === "contas" ? "active" : ""}`}
            href="#"
            onClick={(event) => { event.preventDefault(); setPaginaAtiva("contas"); }}
          >
            <Wallet size={20} />
            Contas
          </a>

          <a className="nav-item" href="#">
            <ArrowLeftRight size={20} />
            Transações
          </a>

          <a className="nav-item" href="#">
            <Tags size={20} />
            Categorias
          </a>

          <a className="nav-item" href="#">
            <TrendingUp size={20} />
            Investimentos
          </a>

          <a className="nav-item" href="#">
            <ChartNoAxesCombined size={20} />
            Relatórios
          </a>
        </nav>

        <div className="sidebar-bottom">
          <a className="nav-item" href="#">
            <Settings size={20} />
            Configurações
          </a>

          <div className="user-profile">
            <div className="avatar">D</div>

            <div>
              <strong>Meu perfil</strong>
              <span>Administrador</span>
            </div>
          </div>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <span className="breadcrumb">Página inicial /</span>
            <h1>{paginaAtiva === "dashboard" ? "Dashboard" : "Contas"}</h1>
          </div>

          <div className="topbar-actions">
            <button className="icon-button" aria-label="Pesquisar">
              <Search size={20} />
            </button>

            <button
              className="icon-button notification"
              aria-label="Notificações"
            >
              <Bell size={20} />
              <span />
            </button>

            <div className="topbar-date">
              <CalendarDays size={17} />
              Dezembro 2026
              <ChevronDown size={15} />
            </div>
          </div>
        </header>

        {paginaAtiva === "dashboard" ? (
          <>
        <section className="welcome-section">
          <div>
            <h2>Visão geral financeira</h2>
            <p>Acompanhe seu patrimônio e suas movimentações.</p>
          </div>

          <button className="primary-button" onClick={abrirModal}>
            <Plus size={18} />
            Nova transação
          </button>
        </section>

        {erroDashboard && (
          <div className="error-message">
            Não foi possível carregar os dados financeiros.
            Verifique se a API Java está em execução.
          </div>
        )}

        <section className="summary-grid">
          <div className="summary-card featured">
            <div className="card-heading">
              <span>Patrimônio total</span>
              <div className="card-icon blue">
                <PiggyBank size={21} />
              </div>
            </div>

            <h2>
              {carregando
                ? "Carregando..."
                : dashboard
                  ? moeda(dashboard.patrimonioTotal)
                  : "Indisponível"}
            </h2>

            <span className="card-description">
              Saldo em contas + investimentos
            </span>
          </div>

          <div className="summary-card">
            <div className="card-heading">
              <span>Saldo em contas</span>
              <div className="card-icon green">
                <Wallet size={21} />
              </div>
            </div>

            <h2>
              {carregando
                ? "Carregando..."
                : dashboard
                  ? moeda(dashboard.saldoTotal)
                  : "Indisponível"}
            </h2>

            <span className="card-description">
              {dashboard?.quantidadeContas ?? 0} contas ativas
            </span>
          </div>

          <div className="summary-card">
            <div className="card-heading">
              <span>Total investido</span>
              <div className="card-icon purple">
                <TrendingUp size={21} />
              </div>
            </div>

            <h2>
              {carregando
                ? "Carregando..."
                : dashboard
                  ? moeda(dashboard.totalInvestido)
                  : "Indisponível"}
            </h2>

            <span className="card-description">
              Capital aplicado líquido de resgates
            </span>
          </div>

          <div className="summary-card">
            <div className="card-heading">
              <span>Resultado do mês</span>
              <div className="card-icon orange">
                <CreditCard size={21} />
              </div>
            </div>

            <h2>
              {carregando
                ? "Carregando..."
                : dashboard
                  ? moeda(dashboard.saldoMes)
                  : "Indisponível"}
            </h2>

            <span className="card-description">
              Receitas menos despesas
            </span>
          </div>
        </section>

        <section className="charts-grid">
          <div className="panel evolution-panel">
            <div className="panel-heading">
              <div>
                <h3>Receitas x despesas</h3>
                <p>Movimentação financeira dos últimos 12 meses</p>
              </div>

              <button className="filter-button">
                Últimos 12 meses
                <ChevronDown size={15} />
              </button>
            </div>

            <div className="chart-area">
              {carregando ? (
                <div className="empty-chart">
                  Carregando evolução mensal...
                </div>
              ) : evolucao.length === 0 ? (
                <div className="empty-chart">
                  Nenhuma movimentação encontrada no período.
                </div>
              ) : (
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={evolucao}>
                    <CartesianGrid
                      strokeDasharray="3 3"
                      vertical={false}
                      stroke="#edf0f5"
                    />

                    <XAxis
                      dataKey="mes"
                      axisLine={false}
                      tickLine={false}
                      tick={{ fill: "#9299a8", fontSize: 12 }}
                    />

                    <YAxis
                      axisLine={false}
                      tickLine={false}
                      tick={{ fill: "#9299a8", fontSize: 12 }}
                      tickFormatter={(value) =>
                        Number(value) === 0
                          ? "R$ 0"
                          : `${(Number(value) / 1000).toLocaleString(
                              "pt-BR",
                              { maximumFractionDigits: 1 }
                            )}k`
                      }
                    />

                    <Tooltip
                      formatter={(value) => moeda(Number(value))}
                      contentStyle={{
                        borderRadius: 10,
                        border: "1px solid #edf0f5",
                      }}
                    />

                    <Legend />

                    <Line
                      type="monotone"
                      dataKey="receitas"
                      name="Receitas"
                      stroke="#16a085"
                      strokeWidth={3}
                      dot={false}
                    />

                    <Line
                      type="monotone"
                      dataKey="despesas"
                      name="Despesas"
                      stroke="#e16c6c"
                      strokeWidth={3}
                      dot={false}
                    />

                    <Line
                      type="monotone"
                      dataKey="resultado"
                      name="Resultado"
                      stroke="#5267df"
                      strokeWidth={3}
                      dot={false}
                    />
                  </LineChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>

          <div className="panel expenses-panel">
            <div className="panel-heading">
              <div>
                <h3>Despesas por categoria</h3>
                <p>Distribuição mensal</p>
              </div>
            </div>

            {carregando ? (
              <div className="empty-chart">
                Carregando despesas...
              </div>
            ) : despesas.length === 0 ? (
              <div className="empty-chart">
                Nenhuma despesa registrada neste período.
              </div>
            ) : (
              <>
                <div className="pie-chart">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={despesas}
                        dataKey="valor"
                        nameKey="nome"
                        innerRadius={65}
                        outerRadius={95}
                        paddingAngle={4}
                      >
                        {despesas.map((item) => (
                          <Cell key={item.nome} fill={item.cor} />
                        ))}
                      </Pie>

                      <Tooltip
                        formatter={(value) => moeda(Number(value))}
                      />
                    </PieChart>
                  </ResponsiveContainer>
                </div>

                <div className="legend">
                  {despesas.map((item) => (
                    <div className="legend-item" key={item.nome}>
                      <span className="legend-name">
                        <i style={{ backgroundColor: item.cor }} />
                        {item.nome}
                      </span>

                      <strong>{moeda(item.valor)}</strong>
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>
        </section>

        <section className="panel transactions-panel">
          <div className="panel-heading">
            <div>
              <h3>Movimentações recentes</h3>
              <p>Últimas movimentações financeiras</p>
            </div>

            <button className="text-button">Ver todas</button>
          </div>

          {carregandoTransacoes ? (
            <div className="empty-chart">
              Carregando movimentações...
            </div>
          ) : erroTransacoes ? (
            <div className="empty-chart">
              Não foi possível carregar as movimentações.
            </div>
          ) : transacoes.length === 0 ? (
            <div className="empty-chart">
              Nenhuma movimentação cadastrada.
            </div>
          ) : (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>DESCRIÇÃO</th>
                    <th>CATEGORIA</th>
                    <th>CONTA</th>
                    <th>DATA</th>
                    <th className="align-right">VALOR</th>
                  </tr>
                </thead>

                <tbody>
                  {transacoesRecentes.map((item) => (
                    <tr key={item.id}>
                      <td>
                        <div className="transaction-name">
                          <div
                            className={`transaction-icon ${
                              item.tipoTransacao === "RECEITA"
                                ? "receita"
                                : "despesa"
                            }`}
                          >
                            {item.tipoTransacao === "RECEITA" ? (
                              <ArrowDownRight size={18} />
                            ) : (
                              <ArrowUpRight size={18} />
                            )}
                          </div>

                          <strong>{item.descricao}</strong>
                        </div>
                      </td>

                      <td>{item.nomeCategoria}</td>
                      <td>{item.nomeConta}</td>
                      <td>{formatarData(item.data)}</td>

                      <td
                        className={`align-right amount ${
                          item.tipoTransacao === "RECEITA"
                            ? "receita"
                            : "despesa"
                        }`}
                      >
                        {item.tipoTransacao === "RECEITA" ? "+" : "-"}
                        {moeda(item.valor)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <footer className="footer">
          FinanceControl © 2026 · Gestão financeira inteligente
        </footer>
          </>
        ) : (
          <ContasPage onContasAlteradas={carregarDashboard} />
        )}
      </main>

      {modalAberto && (
        <div className="modal-overlay" onMouseDown={fecharModal}>
          <div
            className="transaction-modal"
            onMouseDown={(event) => event.stopPropagation()}
          >
            <div className="modal-header">
              <div>
                <h2>Nova transação</h2>
                <p>Preencha os dados da movimentação financeira.</p>
              </div>

              <button
                type="button"
                className="modal-close"
                onClick={fecharModal}
                disabled={salvando}
                aria-label="Fechar"
              >
                <X size={21} />
              </button>
            </div>

            <form onSubmit={salvarTransacao}>
              <div className="modal-body">
                <div className="form-group">
                  <label htmlFor="descricao">Descrição</label>
                  <input
                    id="descricao"
                    type="text"
                    placeholder="Ex.: Conta de energia"
                    maxLength={150}
                    value={formulario.descricao}
                    onChange={(event) =>
                      atualizarCampo("descricao", event.target.value)
                    }
                    required
                  />
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label htmlFor="valor">Valor (R$)</label>
                    <input
                      id="valor"
                      type="number"
                      min="0.01"
                      step="0.01"
                      placeholder="0,00"
                      value={formulario.valor}
                      onChange={(event) =>
                        atualizarCampo("valor", event.target.value)
                      }
                      required
                    />
                  </div>

                  <div className="form-group">
                    <label htmlFor="data">Data</label>
                    <input
                      id="data"
                      type="date"
                      value={formulario.data}
                      onChange={(event) =>
                        atualizarCampo("data", event.target.value)
                      }
                      required
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label>Tipo de transação</label>

                  <div className="transaction-type-options">
                    <button
                      type="button"
                      className={
                        formulario.tipoTransacao === "RECEITA"
                          ? "type-option receita selected"
                          : "type-option receita"
                      }
                      onClick={() =>
                        atualizarCampo("tipoTransacao", "RECEITA")
                      }
                    >
                      <ArrowDownRight size={18} />
                      Receita
                    </button>

                    <button
                      type="button"
                      className={
                        formulario.tipoTransacao === "DESPESA"
                          ? "type-option despesa selected"
                          : "type-option despesa"
                      }
                      onClick={() =>
                        atualizarCampo("tipoTransacao", "DESPESA")
                      }
                    >
                      <ArrowUpRight size={18} />
                      Despesa
                    </button>
                  </div>
                </div>

                <div className="form-group">
                  <label htmlFor="contaId">Conta</label>

                  <select
                    id="contaId"
                    value={formulario.contaId}
                    onChange={(event) =>
                      atualizarCampo("contaId", event.target.value)
                    }
                    required
                  >
                    <option value="">Selecione uma conta</option>

                    {contas.map((conta) => (
                      <option key={conta.id} value={conta.id}>
                        {conta.nome} — {conta.nomeBanco}
                      </option>
                    ))}
                  </select>

                  {contas.length === 0 && (
                    <span className="form-hint">
                      Nenhuma conta ativa disponível.
                    </span>
                  )}
                </div>

                <div className="form-group">
                  <label htmlFor="categoriaId">Categoria</label>

                  <select
                    id="categoriaId"
                    value={formulario.categoriaId}
                    onChange={(event) =>
                      atualizarCampo("categoriaId", event.target.value)
                    }
                    required
                  >
                    <option value="">Selecione uma categoria</option>

                    {categoriasDisponiveis.map((categoria) => (
                      <option key={categoria.id} value={categoria.id}>
                        {categoria.nome}
                      </option>
                    ))}
                  </select>

                  {categoriasDisponiveis.length === 0 && (
                    <span className="form-hint">
                      Nenhuma categoria ativa para este tipo.
                    </span>
                  )}
                </div>

                {erroFormulario && (
                  <div className="form-feedback error">
                    {erroFormulario}
                  </div>
                )}

                {sucessoFormulario && (
                  <div className="form-feedback success">
                    {sucessoFormulario}
                  </div>
                )}
              </div>

              <div className="modal-footer">
                <button
                  type="button"
                  className="secondary-button"
                  onClick={fecharModal}
                  disabled={salvando}
                >
                  Cancelar
                </button>

                <button
                  type="submit"
                  className="primary-button"
                  disabled={
                    salvando ||
                    contas.length === 0 ||
                    categoriasDisponiveis.length === 0
                  }
                >
                  <Save size={17} />
                  {salvando ? "Salvando..." : "Salvar transação"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
