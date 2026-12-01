import { useAuth0 } from "@auth0/auth0-react";
import { Link, useLocation } from "react-router-dom";
import { useEscritorio } from "../App.jsx";
import { AREAS, PAPEIS, iniciais } from "../formatos.js";

const MENU = [
  { rotulo: "Início", para: "/", ativo: (l) => l.pathname === "/" },
  { rotulo: "Cofre", para: "/cofre", ativo: (l) => l.pathname === "/cofre" && !l.search.includes("status=RASCUNHO") },
  { rotulo: "Rascunhos", para: "/cofre?status=RASCUNHO", ativo: (l) => l.search.includes("status=RASCUNHO") },
];

export default function Layout({ children }) {
  const { logout } = useAuth0();
  const { eu, documentos } = useEscritorio();
  const local = useLocation();

  const clientesRecentes = [...new Set(documentos.map((d) => d.cliente).filter(Boolean))].slice(0, 5);

  return (
    <div className="app">
      <nav className="menu" aria-label="Menu principal">
        <Link to="/" className="menu__marca">LexGuard</Link>
        <ul className="menu__lista">
          {MENU.map((item) => (
            <li key={item.para}>
              <Link to={item.para} className="menu__item" aria-current={item.ativo(local) ? "page" : undefined}>
                {item.rotulo}
              </Link>
            </li>
          ))}
        </ul>
        {clientesRecentes.length > 0 && (
          <div className="menu__recentes">
            <h2>Pastas recentes</h2>
            <ul>
              {clientesRecentes.map((cliente) => (
                <li key={cliente}>
                  <Link to={`/cofre?cliente=${encodeURIComponent(cliente)}`}>{cliente}</Link>
                </li>
              ))}
            </ul>
          </div>
        )}
        <div className="menu__usuario">
          <span className="avatar" aria-hidden="true">{iniciais(eu.nome)}</span>
          <div className="menu__usuario-texto">
            <strong>{eu.nome}</strong>
            <span>{PAPEIS[eu.papel] ?? eu.papel} · {AREAS[eu.departamento] ?? eu.departamento}</span>
          </div>
          <button
            type="button"
            className="btn-link"
            onClick={() => logout({ logoutParams: { returnTo: window.location.origin } })}
          >
            Sair
          </button>
        </div>
      </nav>
      <div className="conteudo">{children}</div>
    </div>
  );
}
