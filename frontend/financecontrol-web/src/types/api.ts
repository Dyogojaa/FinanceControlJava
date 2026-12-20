export type Moeda = 'BRL' | 'USD' | 'EUR' | 'GBP' | 'CAD' | 'JPY';
export type TipoMovimento = 'RECEITA' | 'DESPESA';
export interface Usuario { id:number; nome:string; email:string; papel:string }
export interface TokenResposta { tipo:string; token:string; expiracaoMs:number; usuario:Usuario }
export interface Conta { id:number; nome:string; nomeBanco:string; tipoConta:string; moeda:Moeda; saldo:number; ativa:boolean }
export interface Categoria { id:number; nome:string; descricao:string; tipoCategoria:TipoMovimento; ativa:boolean }
export interface Transacao { id:number; descricao:string; valor:number; data:string; tipoTransacao:TipoMovimento; contaId:number; nomeConta:string; categoriaId:number; nomeCategoria:string }
export interface Dashboard { saldoTotal:number; totalInvestido:number; patrimonioTotal:number; totalReceitas:number; totalDespesas:number; saldoMes:number; quantidadeContas:number; quantidadeTransacoes:number; evolucaoMensal:Array<{ano?:number;meses?:Array<{mes:string;moeda?:Moeda;receitas:number;despesas:number;resultado:number}>;mes?:string;receitas?:number;despesas?:number;resultado?:number}>; despesasPorCategoria:Array<{categoria?:string;valor?:number;categorias?:Array<{nomeCategoria:string;totalDespesas:number;moeda?:Moeda;percentual:number}>}>; saldoPorBanco:Array<{banco:string;saldo:number}>; resultadoPorBanco:Array<{banco:string;receitas:number;despesas:number;resultado:number}> }
export interface Transferencia { id:number; descricao:string; valor:number; data:string; contaOrigemId:number; nomeContaOrigem:string; contaDestinoId:number; nomeContaDestino:string }
export interface Investimento { id:number; nome:string; nomeInstituicao:string; tipoInvestimento:string; indexador:string; taxaPercentual:number; valorAplicado:number; moeda:Moeda; dataAplicacao:string; dataVencimento?:string; liquidezDiaria:boolean; contaOrigemId:number; nomeContaOrigem:string }
export interface Resgate { id:number; investimentoId:number; nomeInvestimento:string; contaDestinoId:number; nomeContaDestino:string; valor:number; dataResgate:string; descricao:string }
export interface Cartao { id:number; nome:string; banco:string; bandeira:string; ultimosQuatroDigitos:string; limite:number; limiteUtilizado:number; limiteDisponivel:number; diaFechamento:number; diaVencimento:number; ativo:boolean; contaPagamentoId:number }
export interface Fatura { id:number; cartaoId:number; mesReferencia:string; dataFechamento:string; dataVencimento:string; valorTotal:number; valorPago:number; status:string; valorAberto:number }
export interface Compra { id:number; descricao:string; valorTotal:number; dataCompra:string; quantidadeParcelas:number; cartaoId:number; categoriaId:number }
export interface PosicaoPatrimonial { posicoesPorMoeda:Array<{moeda:Moeda;saldoContas:number;investimentosLiquidos:number;patrimonioTotal:number}> }
export interface Movimentacoes { dataInicio:string;dataFim:string;contas:Array<{contaId:number;nomeConta:string;nomeBanco:string;moeda:Moeda;receitas:number;despesas:number;resultado:number;quantidadeMovimentacoes:number}> }
export interface Extrato { dataInicio:string;dataFim:string;totaisPorMoeda:Array<{moeda:Moeda;receitas:number;despesas:number;resultado:number}>;lancamentos:Array<Transacao & {moeda:Moeda}> }
export interface Evolucao { ano:number;meses:Array<{mes:string;moeda:Moeda;receitas:number;despesas:number;resultado:number}> }
export interface DespesasCategoria { dataInicio:string;dataFim:string;categorias:Array<{categoriaId:number;nomeCategoria:string;moeda:Moeda;totalDespesas:number;percentual:number}> }
