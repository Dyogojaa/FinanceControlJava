
import { api } from "./api";
import type { Transacao } from "../types/transacao";

export interface TransacaoCadastro {
  descricao: string;
  valor: number;
  data: string;
  tipoTransacao: "RECEITA" | "DESPESA";
  contaId: number;
  categoriaId: number;
}

export async function listarTransacoes(): Promise<Transacao[]> {
  const resposta = await api.get<Transacao[]>("/transacoes");

  return resposta.data;
}

export async function cadastrarTransacao(
  dados: TransacaoCadastro
): Promise<Transacao> {
  const resposta = await api.post<Transacao>("/transacoes", dados);

  return resposta.data;
}
