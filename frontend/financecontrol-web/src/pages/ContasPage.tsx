
import { useEffect, useMemo, useState } from "react";
import {
  Plus,
  Search,
  Wallet,
  Pencil,
  Trash2,
  X,
  Save,
  Landmark,
  PiggyBank,
  CreditCard,
  CircleDollarSign,
  CheckCircle2,
  Ban,
} from "lucide-react";

import type { Conta } from "../types/conta";
import {
  listarContas,
  cadastrarConta,
  atualizarConta,
  excluirConta,
} from "../services/contaService";

import type { ContaCadastro, TipoConta } from "../services/contaService";

import "./ContasPage.css";

interface ContasPageProps {
  onContasAlteradas?: () => void;
}

const tiposConta: { valor: TipoConta; descricao: string }[] = [
  { valor: "CONTA_CORRENTE", descricao: "Conta corrente" },
  { valor: "CONTA_POUPANCA", descricao: "Conta poupança" },
  { valor: "CARTEIRA", descricao: "Carteira" },
  { valor: "CONTA_INVESTIMENTO", descricao: "Conta investimento" },
];

const formularioInicial: ContaCadastro = {
  nome: "",
  nomeBanco: "",
  tipoConta: "CONTA_CORRENTE",
  saldo: 0,
  ativa: true,
};

function formatarMoeda(valor: number): string {
  return valor.toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
  });
}

function obterDescricaoTipo(tipo: string): string {
  return tiposConta.find((item) => item.valor === tipo)?.descricao ?? tipo;
}

function obterIconeTipo(tipo: string) {
  switch (tipo) {
    case "CONTA_POUPANCA":
      return PiggyBank;
    case "CONTA_INVESTIMENTO":
      return CircleDollarSign;
    case "CARTEIRA":
      return Wallet;
    default:
      return Landmark;
  }
}

export default function ContasPage({
  onContasAlteradas,
}: ContasPageProps) {
  const [contas, setContas] = useState<Conta[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");
  const [pesquisa, setPesquisa] = useState("");

  const [modalAberto, setModalAberto] = useState(false);
  const [contaEditando, setContaEditando] = useState<number | null>(null);
  const [formulario, setFormulario] =
    useState<ContaCadastro>(formularioInicial);
  const [salvando, setSalvando] = useState(false);
  const [erroFormulario, setErroFormulario] = useState("");

  async function carregarContas() {
    try {
      setCarregando(true);
      setErro("");

      const dados = await listarContas();
      setContas(dados);
    } catch {
      setErro("Não foi possível carregar as contas. Verifique a conexão com a API.");
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregarContas();
  }, []);

  const contasFiltradas = useMemo(() => {
    const termo = pesquisa.toLowerCase().trim();

    if (!termo) return contas;

    return contas.filter(
      (conta) =>
        conta.nome.toLowerCase().includes(termo) ||
        (conta.nomeBanco ?? "").toLowerCase().includes(termo) ||
        obterDescricaoTipo(conta.tipoConta).toLowerCase().includes(termo)
    );
  }, [contas, pesquisa]);

  const totalSaldo = contas
    .filter((conta) => conta.ativa)
    .reduce((total, conta) => total + conta.saldo, 0);

  const quantidadeAtivas = contas.filter((conta) => conta.ativa).length;

  function abrirCadastro() {
    setContaEditando(null);
    setFormulario({ ...formularioInicial });
    setErroFormulario("");
    setModalAberto(true);
  }

  function abrirEdicao(conta: Conta) {
    setContaEditando(conta.id);

    setFormulario({
      nome: conta.nome,
      nomeBanco: conta.nomeBanco ?? "",
      tipoConta: conta.tipoConta as TipoConta,
      saldo: conta.saldo,
      ativa: conta.ativa,
    });

    setErroFormulario("");
    setModalAberto(true);
  }

  function fecharModal() {
    if (salvando) return;

    setModalAberto(false);
    setContaEditando(null);
    setFormulario({ ...formularioInicial });
    setErroFormulario("");
  }

  function atualizarCampo<K extends keyof ContaCadastro>(
    campo: K,
    valor: ContaCadastro[K]
  ) {
    setFormulario((anterior) => ({
      ...anterior,
      [campo]: valor,
    }));
  }

  async function salvarConta(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setSalvando(true);
      setErroFormulario("");

      if (contaEditando !== null) {
        await atualizarConta(contaEditando, formulario);
      } else {
        await cadastrarConta(formulario);
      }

      setModalAberto(false);
      setFormulario({ ...formularioInicial });
      setContaEditando(null);

      await carregarContas();
      onContasAlteradas?.();
    } catch (error: any) {
      const mensagem =
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        "Não foi possível salvar a conta. Verifique os dados informados.";

      setErroFormulario(mensagem);
    } finally {
      setSalvando(false);
    }
  }

  async function removerConta(conta: Conta) {
    const confirmar = window.confirm(
      `Deseja realmente excluir a conta "${conta.nome}"?`
    );

    if (!confirmar) return;

    try {
      setErro("");

      await excluirConta(conta.id);

      await carregarContas();
      onContasAlteradas?.();
    } catch (error: any) {
      const mensagem =
        error.response?.data?.mensagem ||
        error.response?.data?.message ||
        "Não foi possível excluir a conta.";

      setErro(mensagem);
    }
  }

  return (
    <div className="contas-page">
      <section className="contas-page-header">
        <div>
          <h1>Contas</h1>
          <p>Gerencie suas contas bancárias e acompanhe seus saldos.</p>
        </div>

        <button className="contas-primary-button" onClick={abrirCadastro}>
          <Plus size={18} />
          Nova conta
        </button>
      </section>

      <section className="contas-summary">
        <div className="contas-summary-card">
          <div className="contas-summary-icon">
            <Wallet size={22} />
          </div>
          <div>
            <span>Saldo total em contas ativas</span>
            <strong>{formatarMoeda(totalSaldo)}</strong>
          </div>
        </div>

        <div className="contas-summary-card">
          <div className="contas-summary-icon">
            <Landmark size={22} />
          </div>
          <div>
            <span>Total de contas cadastradas</span>
            <strong>{contas.length}</strong>
          </div>
        </div>

        <div className="contas-summary-card">
          <div className="contas-summary-icon">
            <CheckCircle2 size={22} />
          </div>
          <div>
            <span>Contas ativas</span>
            <strong>{quantidadeAtivas}</strong>
          </div>
        </div>
      </section>

      <section className="contas-list-panel">
        <div className="contas-list-header">
          <div>
            <h2>Minhas contas</h2>
            <p>Contas cadastradas no FinanceControl</p>
          </div>

          <div className="contas-search">
            <Search size={18} />
            <input
              type="text"
              placeholder="Buscar conta ou banco..."
              value={pesquisa}
              onChange={(event) => setPesquisa(event.target.value)}
            />
          </div>
        </div>

        {erro && <div className="contas-error">{erro}</div>}

        {carregando ? (
          <div className="contas-empty">Carregando contas...</div>
        ) : contasFiltradas.length === 0 ? (
          <div className="contas-empty">
            <Wallet size={34} />
            <strong>Nenhuma conta encontrada</strong>
            <span>
              {pesquisa
                ? "Tente alterar sua pesquisa."
                : "Cadastre sua primeira conta para começar."}
            </span>
          </div>
        ) : (
          <div className="contas-grid">
            {contasFiltradas.map((conta) => {
              const IconeTipo = obterIconeTipo(conta.tipoConta);

              return (
                <article className="conta-card" key={conta.id}>
                  <div className="conta-card-top">
                    <div className="conta-card-icon">
                      <IconeTipo size={23} />
                    </div>

                    <span
                      className={`conta-status ${
                        conta.ativa ? "ativa" : "inativa"
                      }`}
                    >
                      {conta.ativa ? "Ativa" : "Inativa"}
                    </span>
                  </div>

                  <div className="conta-card-info">
                    <h3>{conta.nome}</h3>
                    <span>{conta.nomeBanco || "Banco não informado"}</span>
                    <small>{obterDescricaoTipo(conta.tipoConta)}</small>
                  </div>

                  <div className="conta-card-balance">
                    <span>Saldo disponível</span>
                    <strong>{formatarMoeda(conta.saldo)}</strong>
                  </div>

                  <div className="conta-card-actions">
                    <button
                      type="button"
                      onClick={() => abrirEdicao(conta)}
                      title="Editar conta"
                    >
                      <Pencil size={16} />
                      Editar
                    </button>

                    <button
                      type="button"
                      className="conta-delete-button"
                      onClick={() => removerConta(conta)}
                      title="Excluir conta"
                    >
                      <Trash2 size={16} />
                    </button>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </section>

      {modalAberto && (
        <div className="contas-modal-overlay" onClick={fecharModal}>
          <div
            className="contas-modal"
            onClick={(event) => event.stopPropagation()}
          >
            <div className="contas-modal-header">
              <div>
                <h2>
                  {contaEditando !== null ? "Editar conta" : "Nova conta"}
                </h2>
                <p>Informe os dados da conta.</p>
              </div>

              <button
                type="button"
                className="contas-close-button"
                onClick={fecharModal}
              >
                <X size={20} />
              </button>
            </div>

            <form onSubmit={salvarConta}>
              <div className="contas-modal-body">
                <div className="contas-form-group">
                  <label htmlFor="nome">Nome da conta *</label>
                  <input
                    id="nome"
                    type="text"
                    maxLength={100}
                    required
                    value={formulario.nome}
                    onChange={(event) =>
                      atualizarCampo("nome", event.target.value)
                    }
                    placeholder="Ex.: Conta Principal"
                  />
                </div>

                <div className="contas-form-group">
                  <label htmlFor="nomeBanco">Banco</label>
                  <input
                    id="nomeBanco"
                    type="text"
                    maxLength={100}
                    value={formulario.nomeBanco}
                    onChange={(event) =>
                      atualizarCampo("nomeBanco", event.target.value)
                    }
                    placeholder="Ex.: Banco Inter"
                  />
                </div>

                <div className="contas-form-group">
                  <label htmlFor="tipoConta">Tipo de conta *</label>
                  <select
                    id="tipoConta"
                    required
                    value={formulario.tipoConta}
                    onChange={(event) =>
                      atualizarCampo(
                        "tipoConta",
                        event.target.value as TipoConta
                      )
                    }
                  >
                    {tiposConta.map((tipo) => (
                      <option key={tipo.valor} value={tipo.valor}>
                        {tipo.descricao}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="contas-form-group">
                  <label htmlFor="saldo">Saldo inicial (R$) *</label>
                  <input
                    id="saldo"
                    type="number"
                    min="0"
                    step="0.01"
                    required
                    value={formulario.saldo}
                    onChange={(event) =>
                      atualizarCampo("saldo", Number(event.target.value))
                    }
                  />
                </div>

                <label className="contas-checkbox">
                  <input
                    type="checkbox"
                    checked={formulario.ativa}
                    onChange={(event) =>
                      atualizarCampo("ativa", event.target.checked)
                    }
                  />
                  Conta ativa
                </label>

                {erroFormulario && (
                  <div className="contas-error">{erroFormulario}</div>
                )}
              </div>

              <div className="contas-modal-footer">
                <button
                  type="button"
                  className="contas-secondary-button"
                  onClick={fecharModal}
                  disabled={salvando}
                >
                  Cancelar
                </button>

                <button
                  type="submit"
                  className="contas-primary-button"
                  disabled={salvando}
                >
                  <Save size={17} />
                  {salvando ? "Salvando..." : "Salvar conta"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
