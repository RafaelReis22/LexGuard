import { useAuth0 } from "@auth0/auth0-react";
import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { Navigate, Route, Routes } from "react-router-dom";
import { useApi } from "./api.js";
import Layout from "./components/Layout.jsx";
import Cofre from "./pages/Cofre.jsx";
import Inicio from "./pages/Inicio.jsx";

const EscritorioContext = createContext(null);

/** Usuário logado e documentos que ele pode ler, compartilhados entre menu e páginas. */
export function useEscritorio() {
  return useContext(EscritorioContext);
}

function Entrar() {
  const { loginWithRedirect } = useAuth0();
  return (
    <main className="entrada">
      <div className="entrada__caixa">
        <h1 className="entrada__marca">LexGuard</h1>
        <p>Documentos do escritório com controle de acesso por área e histórico de cada versão.</p>
        <button type="button" className="btn btn--escuro btn--grande" onClick={() => loginWithRedirect()}>
          Entrar com a conta do escritório
        </button>
        <small>Acesso restrito a membros do escritório.</small>
      </div>
    </main>
  );
}

function Escritorio() {
  const api = useApi();
  const [eu, setEu] = useState(null);
  const [documentos, setDocumentos] = useState(null);
  const [erro, setErro] = useState(null);

  const recarregar = useCallback(async () => {
    try {
      const [usuario, lista] = await Promise.all([api.eu(), api.listar()]);
      setEu(usuario);
      setDocumentos(lista);
      setErro(null);
    } catch (e) {
      setErro(e.message);
    }
  }, [api]);

  useEffect(() => {
    recarregar();
  }, [recarregar]);

  if (erro && !documentos) {
    return (
      <main className="entrada">
        <div className="entrada__caixa">
          <h1 className="entrada__marca">LexGuard</h1>
          <p className="alerta alerta--erro">{erro}</p>
          <button type="button" className="btn btn--escuro" onClick={recarregar}>Tentar de novo</button>
        </div>
      </main>
    );
  }
  if (!documentos) return <main className="carregando">Carregando o escritório…</main>;

  return (
    <EscritorioContext.Provider value={{ eu, documentos, recarregar }}>
      <Layout>
        <Routes>
          <Route path="/" element={<Inicio />} />
          <Route path="/cofre" element={<Cofre />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Layout>
    </EscritorioContext.Provider>
  );
}

export default function App() {
  const { isAuthenticated, isLoading } = useAuth0();
  if (isLoading) return <main className="carregando">Carregando…</main>;
  return isAuthenticated ? <Escritorio /> : <Entrar />;
}
