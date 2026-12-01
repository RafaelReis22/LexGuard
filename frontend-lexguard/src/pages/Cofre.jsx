import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useApi } from "../api.js";
import { useEscritorio } from "../App.jsx";
import FormularioDocumento from "../components/FormularioDocumento.jsx";
import PainelDocumento from "../components/PainelDocumento.jsx";
import Situacao from "../components/Situacao.jsx";
import { AREAS, SITUACOES, formatarData } from "../formatos.js";

function corresponde(doc, termo) {
  const t = termo.toLowerCase();
  return [doc.titulo, doc.cliente, doc.numeroProcesso].some((campo) => campo?.toLowerCase().includes(t));
}

export default function Cofre() {
  const api = useApi();
  const navegar = useNavigate();
  const { eu, documentos, recarregar } = useEscritorio();
  const [params, setParams] = useSearchParams();
  const [criando, setCriando] = useState(false);

  const cliente = params.get("cliente");
  const status = params.get("status");
  const termo = params.get("q") ?? "";
  const selecionado = params.get("doc");

  const daPasta = documentos.filter((d) => !cliente || d.cliente === cliente);
  const visiveis = daPasta
    .filter((d) => !status || d.status === status)
    .filter((d) => !termo || corresponde(d, termo));

  function mudar(chave, valor) {
    const novos = new URLSearchParams(params);
    if (valor) novos.set(chave, valor);
    else novos.delete(chave);
    setParams(novos, { replace: chave === "q" });
  }

  const titulo = cliente ?? (status === "RASCUNHO" ? "Rascunhos" : "Todos os documentos");
  const areas = [...new Set(daPasta.map((d) => AREAS[d.departamento]))].join(", ");

  return (
    <div className="cofre">
      <main className="cofre__principal">
        <div className="trilha">
          <Link to="/cofre">Cofre</Link>
          {cliente && <> / <span>{cliente}</span></>}
        </div>
        <div className="cofre__topo">
          <div>
            <h1>{titulo}</h1>
            <p>
              {daPasta.length} {daPasta.length === 1 ? "documento" : "documentos"}
              {areas && ` · ${areas}`} · arquivos com acesso por link temporário
            </p>
          </div>
          {eu.podeCriar && (
            <button type="button" className="btn btn--escuro" onClick={() => setCriando(true)}>Nova peça</button>
          )}
        </div>

        <div className="filtros">
          <div className="filtros__situacao" role="group" aria-label="Filtrar por situação">
            <button type="button" className="filtro" aria-pressed={!status} onClick={() => mudar("status", null)}>
              Todos {daPasta.length}
            </button>
            {Object.entries(SITUACOES).map(([valor, rotulo]) => (
              <button key={valor} type="button" className="filtro" aria-pressed={status === valor}
                onClick={() => mudar("status", valor)}>
                {rotulo}s {daPasta.filter((d) => d.status === valor).length}
              </button>
            ))}
          </div>
          <label className="filtros__busca">
            <span className="sr-only">Buscar nesta lista</span>
            <input value={termo} onChange={(e) => mudar("q", e.target.value)} placeholder="Buscar nesta lista" />
          </label>
        </div>

        {visiveis.length === 0 ? (
          <p className="vazio vazio--caixa">
            {termo ? `Nada encontrado para “${termo}”.` : "Nenhum documento aqui ainda."}
          </p>
        ) : (
          <div className="tabela-caixa">
            <table className="tabela">
              <thead>
                <tr>
                  <th scope="col">Documento</th>
                  <th scope="col">Situação</th>
                  <th scope="col">Área</th>
                  <th scope="col">Responsável</th>
                  <th scope="col" className="direita">Alterado</th>
                </tr>
              </thead>
              <tbody>
                {visiveis.map((d) => (
                  <tr key={d.id} aria-selected={d.id === selecionado}>
                    <td>
                      <button type="button" className="tabela__doc" onClick={() => mudar("doc", d.id)}>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
                          <path d="M14 3H7a2 2 0 00-2 2v14a2 2 0 002 2h10a2 2 0 002-2V8l-5-5z" /><path d="M14 3v5h5" />
                        </svg>
                        <span>
                          <strong>{d.titulo}</strong>
                          {(d.cliente || d.numeroProcesso) && (
                            <small>{[!cliente && d.cliente, d.numeroProcesso && `Proc. ${d.numeroProcesso}`].filter(Boolean).join(" · ")}</small>
                          )}
                        </span>
                      </button>
                    </td>
                    <td><Situacao status={d.status} /></td>
                    <td>{AREAS[d.departamento]}</td>
                    <td className="nowrap">{d.donoAtualNome ?? "—"}</td>
                    <td className="direita suave">{formatarData(d.atualizadoEm)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </main>

      {selecionado ? (
        <PainelDocumento key={selecionado} id={selecionado} />
      ) : (
        <aside className="painel painel--vazio">
          <p>Escolha um documento para ver o resumo, as versões e quem tem acesso.</p>
        </aside>
      )}

      {criando && (
        <FormularioDocumento
          titulo="Nova peça"
          inicial={cliente ? { cliente } : undefined}
          departamentoPadrao={eu.departamento}
          aoFechar={() => setCriando(false)}
          aoSalvar={async (dados) => {
            const novo = await api.criar(dados);
            setCriando(false);
            await recarregar();
            navegar(`/cofre?doc=${novo.id}`);
          }}
        />
      )}
    </div>
  );
}
