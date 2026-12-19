
export interface EvolucaoMensal {
  mes: string;
  receitas: number;
  despesas: number;
  resultado: number;
}

export interface DespesasPorCategoria {
  categoria: string;
  valor: number;
}

export interface SaldoPorBanco {
  banco: string;
  saldo: number;
}

export interface ResultadoPorBanco {
  banco: string;
  receitas: number;
  despesas: number;
  resultado: number;
}

export interface DashboardResumo {
  saldoTotal: number;
  totalInvestido: number;
  patrimonioTotal: number;
  totalReceitas: number;
  totalDespesas: number;
  saldoMes: number;
  quantidadeContas: number;
  quantidadeTransacoes: number;
  evolucaoMensal: EvolucaoMensal[];
  despesasPorCategoria: DespesasPorCategoria[];
  saldoPorBanco: SaldoPorBanco[];
  resultadoPorBanco: ResultadoPorBanco[];
}
