
export type TipoTransacao = "RECEITA" | "DESPESA";

export interface Transacao {
  id: number;
  descricao: string;
  valor: number;
  data: string;
  tipoTransacao: TipoTransacao;
  contaId: number;
  nomeConta: string;
  categoriaId: number;
  nomeCategoria: string;
}
