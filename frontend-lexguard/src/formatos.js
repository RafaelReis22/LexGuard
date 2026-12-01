export const AREAS = {
  TRABALHISTA: "Trabalhista",
  TRIBUTARIO: "Tributário",
  CRIMINAL: "Criminal",
  CIVEL: "Cível",
  SOCIETARIO: "Societário",
};

export const SITUACOES = {
  RASCUNHO: "Rascunho",
  PUBLICADO: "Publicado",
  ARQUIVADO: "Arquivado",
};

export const PAPEIS = {
  INTERN: "Estagiário",
  SENIOR_LAWYER: "Advogado sênior",
  PARTNER: "Sócio",
};

/** O backend manda LocalDateTime sem fuso ("2026-12-01T10:42:00"): é hora local do servidor. */
export function formatarData(iso) {
  if (!iso) return "";
  const data = new Date(iso);
  const hoje = new Date();
  const hora = data.toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" });
  if (data.toDateString() === hoje.toDateString()) return `hoje, ${hora}`;
  const ontem = new Date(hoje);
  ontem.setDate(hoje.getDate() - 1);
  if (data.toDateString() === ontem.toDateString()) return `ontem, ${hora}`;
  return data.toLocaleDateString("pt-BR");
}

export function saudacao(data = new Date()) {
  const h = data.getHours();
  if (h < 12) return "Bom dia";
  if (h < 18) return "Boa tarde";
  return "Boa noite";
}

export function primeiroNome(nome) {
  return (nome ?? "").split(/[\s@]/)[0] || "";
}

export function iniciais(nome) {
  const partes = (nome ?? "").split(" ").filter(Boolean);
  return ((partes[0]?.[0] ?? "") + (partes.length > 1 ? partes.at(-1)[0] : "")).toUpperCase() || "?";
}
