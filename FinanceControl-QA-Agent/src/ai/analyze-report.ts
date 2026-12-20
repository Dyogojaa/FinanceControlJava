import fs from 'node:fs/promises';
import { env } from '../config/env.js';

const reportPath = process.argv[2] ?? 'test-results/results.json';
const report = JSON.parse(await fs.readFile(reportPath, 'utf8'));
const summary = {
  stats: report.stats,
  failed: (report.suites ?? []).flatMap((suite: any) => collectFailures(suite)),
};
function collectFailures(suite: any): unknown[] {
  const own = (suite.specs ?? []).flatMap((spec: any) => (spec.tests ?? []).flatMap((test: any) =>
    (test.results ?? []).filter((result: any) => result.status === 'failed').map((result: any) => ({
      title: spec.title, file: spec.file, error: result.error?.message, steps: result.steps,
    }))));
  return [...own, ...(suite.suites ?? []).flatMap(collectFailures)];
}

if (!env.openAiKey) {
  console.log(JSON.stringify(summary, null, 2));
  console.log('\nOPENAI_API_KEY não configurada: relatório técnico exibido sem análise por IA.');
  process.exit(0);
}
const response = await fetch('https://api.openai.com/v1/responses', {
  method: 'POST',
  headers: { Authorization: `Bearer ${env.openAiKey}`, 'Content-Type': 'application/json' },
  body: JSON.stringify({
    model: env.openAiModel,
    input: `Analise este relatório de testes do FinanceControl. Não invente causas. Separe falhas confirmadas, hipóteses e próximos passos. Não recomende alterar dados de produção.\n${JSON.stringify(summary)}`,
  }),
});
if (!response.ok) throw new Error(`OpenAI API respondeu HTTP ${response.status}: ${await response.text()}`);
const result = await response.json() as any;
console.log(result.output_text ?? JSON.stringify(result, null, 2));
