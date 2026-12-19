import { api } from "./api";
import type { DashboardResumo } from "../types/dashboard";

export async function obterDashboard(): Promise<DashboardResumo> {
  const resposta = await api.get<DashboardResumo>("/dashboard");

  return resposta.data;
}