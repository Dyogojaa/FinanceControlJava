import 'dotenv/config';

export const env = {
  baseUrl: process.env.BASE_URL ?? 'http://localhost:8080',
  frontendUrl: process.env.FRONTEND_URL ?? 'http://localhost:5173',
  adminEmail: process.env.QA_ADMIN_EMAIL ?? '',
  adminPassword: process.env.QA_ADMIN_PASSWORD ?? '',
  userEmail: process.env.QA_USER_EMAIL ?? '',
  userPassword: process.env.QA_USER_PASSWORD ?? '',
  allowMutations: process.env.QA_ALLOW_MUTATIONS === 'true',
  openAiKey: process.env.OPENAI_API_KEY ?? '',
  openAiModel: process.env.OPENAI_MODEL ?? 'gpt-6',
};
