import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useApi } from "../api.js";
import { useEscritorio } from "../App.jsx";
import FormularioDocumento from "../components/FormularioDocumento.jsx";
import { AREAS, formatarData, primeiroNome, saudacao } from "../formatos.js";

const SEM_CLIENTE = "Sem cliente";

export default function Inicio() {
  const api = useApi();
  const navegar = useNavigate();
  const { eu, documentos, recarregar } = useEscritorio();
  const [busca, setBusca] = useState("");
  const [criando, setCriando] = useState(false);

  const rascunhos = documentos.filter((d) => d.status === "RASCUNHO").slice(0, 5);
  const pastas = Object.entries(
    documentos.reduce((acc, d) => {
      const chave = d.cliente ?? SEM_CLIENTE;
      acc[chave] = acc[chave] ?? { total: 0, areas: new Set() };
      acc[chave].total += 1;
      acc[chave].areas.add(AREAS[d.departamento]);
      return acc;
    }, {}),
  );

  function buscar(e) {
    e.preventDefault();
    navegar(busca.trim() ? `/cofre?q=${encodeURIComponent(busca.trim())}` : "/cofre");
  }

  return (
    <main className="inicio">
      <h1 className="inicio__saudacao">{saudacao()}, {primeiroNome(eu.nome)}</h1>

      <form className="busca" role="search" onSubmit={buscar}>
        <label htmlFor="busca-inicio" className="sr-only">Buscar no escritório</label>
        <input
          id="busca-inicio"
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
          placeholder="Procure uma peça, cliente, processo ou trecho do texto"
        />
        <div className="busca__rodape">
          <span>Busca nos {documentos.length} documentos que você pode ler</span>
          <button type="submit" className="btn btn--escuro">Buscar</button>
        </div>
      </form>

      <div className="atalhos">
        {eu.podeCriar && (
          <button type="button" className="atalho" onClick={() => setCriando(true)}>Nova peça</button>
        )}
        <Link className="atalho" to="/cofre?status=RASCUNHO">Ver rascunhos</Link>
        <Link className="atalho" to="/cofre">Abrir o cofre</Link>
      </div>

      <section className="bloco">
        <div className="bloco__topo">
          <h2>{eu.podeCriar ? "Seus rascunhos" : "Rascunhos da sua área"}</h2>
          <Link to="/cofre?status=RASCUNHO" className="link-suave">Ver todos</Link>
        </div>
        {rascunhos.length === 0 ? (
          <p className="vazio">Nenhum rascunho esperando por enquanto.</p>
        ) : (
          <ul className="lista-cartao">
            {rascunhos.map((d) => (
              <li key={d.id}>
                <div className="lista-cartao__texto">
                  <strong>{d.titulo}</strong>
                  <span>
                    {[d.cliente, d.numeroProcesso && `Proc. ${d.numeroProcesso}`,
                      d.atualizadoPorNome && `${d.atualizadoPorNome} editou ${formatarData(d.atualizadoEm)}`]
                      .filter(Boolean).join(" · ")}
                  </span>
                </div>
                <Link className="btn btn--claro" to={`/cofre?status=RASCUNHO&doc=${d.id}`}>Revisar</Link>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="bloco">
        <div className="bloco__topo"><h2>Pastas do cofre</h2></div>
        {pastas.length === 0 ? (
          <p className="vazio">O cofre ainda está vazio para você.</p>
        ) : (
          <div className="pastas">
            {pastas.map(([cliente, info]) => (
              <Link
                key={cliente}
                className="pasta"
                to={cliente === SEM_CLIENTE ? "/cofre" : `/cofre?cliente=${encodeURIComponent(cliente)}`}
              >
                <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" aria-hidden="true">
                  <path d="M3 7a2 2 0 012-2h4l2 2h8a2 2 0 012 2v8a2 2 0 01-2 2H5a2 2 0 01-2-2V7z" />
                </svg>
                <strong>{cliente}</strong>
                <span>{info.total} {info.total === 1 ? "documento" : "documentos"} · {[...info.areas].join(", ")}</span>
              </Link>
            ))}
          </div>
        )}
      </section>

      {criando && (
        <FormularioDocumento
          titulo="Nova peça"
          departamentoPadrao={eu.departamento}
          aoFechar={() => setCriando(false)}
          aoSalvar={async (dados) => {
            const novo = await api.criar(dados);
            await recarregar();
            navegar(`/cofre?doc=${novo.id}`);
          }}
        />
      )}
    </main>
  );
}
