
export type TipoCategoria = "RECEITA" | "DESPESA";

export interface Categoria {
  id: number;
  nome: string;
  descricao: string;
  tipoCategoria: TipoCategoria;
  ativa: boolean;
}
