
import { api } from "./api";
import type { Conta } from "../types/conta";

export type TipoConta =
  | "CONTA_CORRENTE"
  | "CONTA_POUPANCA"
  | "CARTEIRA"
  | "CONTA_INVESTIMENTO";

export interface ContaCadastro {
  nome: string;
  nomeBanco: string;
  tipoConta: TipoConta;
  saldo: number;
  ativa: boolean;
}

export async function listarContas(): Promise<Conta[]> {
  const resposta = await api.get<Conta[]>("/contas");
  return resposta.data;
}

export async function buscarConta(id: number): Promise<Conta> {
  const resposta = await api.get<Conta>(`/contas/${id}`);
  return resposta.data;
}

export async function cadastrarConta(
  dados: ContaCadastro
): Promise<Conta> {
  const resposta = await api.post<Conta>("/contas", dados);
  return resposta.data;
}

export async function atualizarConta(
  id: number,
  dados: ContaCadastro
): Promise<Conta> {
  const resposta = await api.put<Conta>(`/contas/${id}`, dados);
  return resposta.data;
}

export async function excluirConta(id: number): Promise<void> {
  await api.delete(`/contas/${id}`);
}
