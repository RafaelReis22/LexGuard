import { useAuth0 } from "@auth0/auth0-react";
import { useMemo } from "react";
import { config } from "./config.js";

export class ErroApi extends Error {
  constructor(mensagem, status) {
    super(mensagem);
    this.status = status;
  }
}

const MENSAGENS_POR_STATUS = {
  401: "Sua sessão expirou. Entre de novo.",
  403: "Você não tem permissão para isso.",
  404: "Não encontramos esse documento.",
};

async function lerErro(resposta) {
  try {
    const corpo = await resposta.json();
    if (corpo?.mensagem) return corpo.mensagem;
  } catch {
    // corpo vazio ou não-JSON: cai na mensagem padrão do status
  }
  return MENSAGENS_POR_STATUS[resposta.status] ?? "Algo deu errado. Tente de novo.";
}

/** Cliente da API do LexGuard: cada chamada leva o token do Auth0. */
export function useApi() {
  const { getAccessTokenSilently } = useAuth0();

  return useMemo(() => {
    async function chamar(caminho, { metodo = "GET", corpo, formulario } = {}) {
      const token = await getAccessTokenSilently();
      const headers = { Authorization: `Bearer ${token}` };
      let body;
      if (formulario) body = formulario;
      else if (corpo !== undefined) {
        headers["Content-Type"] = "application/json";
        body = JSON.stringify(corpo);
      }
      const resposta = await fetch(`${config.apiUrl}${caminho}`, { method: metodo, headers, body });
      if (!resposta.ok) throw new ErroApi(await lerErro(resposta), resposta.status);
      return resposta.status === 204 ? null : resposta.json();
    }

    return {
      eu: () => chamar("/api/me"),
      listar: (filtros = {}) => {
        const params = new URLSearchParams(Object.entries(filtros).filter(([, v]) => v));
        const sufixo = params.toString() ? `?${params}` : "";
        return chamar(`/api/documentos${sufixo}`);
      },
      abrir: (id) => chamar(`/api/documentos/${id}`),
      versoes: (id) => chamar(`/api/documentos/${id}/versoes`),
      criar: (dados) => chamar("/api/documentos", { metodo: "POST", corpo: dados }),
      atualizar: (id, dados) => chamar(`/api/documentos/${id}`, { metodo: "PUT", corpo: dados }),
      publicar: (id) => chamar(`/api/documentos/${id}/publicar`, { metodo: "POST" }),
      enviarArquivo: (id, arquivo) => {
        const formulario = new FormData();
        formulario.append("arquivo", arquivo);
        return chamar(`/api/documentos/${id}/arquivo`, { metodo: "POST", formulario });
      },
      linkDeDownload: (id) => chamar(`/api/documentos/${id}/download`),
    };
  }, [getAccessTokenSilently]);
}
