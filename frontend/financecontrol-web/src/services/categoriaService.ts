
import { api } from "./api";
import type { Categoria } from "../types/categoria";

export async function listarCategorias(): Promise<Categoria[]> {
  const resposta = await api.get<Categoria[]>("/categorias");

  return resposta.data;
}
