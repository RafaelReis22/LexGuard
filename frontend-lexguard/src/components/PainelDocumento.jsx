import { useCallback, useEffect, useRef, useState } from "react";
import { useApi } from "../api.js";
import { useEscritorio } from "../App.jsx";
import { AREAS, SITUACOES, formatarData } from "../formatos.js";
import FormularioDocumento from "./FormularioDocumento.jsx";
import Situacao from "./Situacao.jsx";

/** O que mudou de uma versão para a anterior (a lista vem da mais nova para a mais antiga). */
function descreverVersao(versao, anterior) {
  if (!anterior) return "Documento criado";
  if (anterior.status !== versao.status) return SITUACOES[versao.status] ?? versao.status;
  if (anterior.titulo !== versao.titulo) return "Título alterado";
  return "Alterações salvas";
}

/** Painel da direita no cofre: resumo, ações permitidas pelo OPA, versões e quem acessa. */
export default function PainelDocumento({ id }) {
  const api = useApi();
  const { recarregar } = useEscritorio();
  const [doc, setDoc] = useState(null);
  const [versoes, setVersoes] = useState([]);
  const [erro, setErro] = useState(null);
  const [aviso, setAviso] = useState(null);
  const [ocupado, setOcupado] = useState(false);
  const [editando, setEditando] = useState(false);
  const seletorArquivo = useRef(null);

  const carregar = useCallback(async () => {
    setErro(null);
    try {
      const [detalhe, lista] = await Promise.all([api.abrir(id), api.versoes(id)]);
      setDoc(detalhe);
      setVersoes(lista);
    } catch (e) {
      setErro(e.message);
    }
  }, [api, id]);

  useEffect(() => {
    setDoc(null);
    setAviso(null);
    carregar();
  }, [carregar]);

  async function executar(acao, mensagemDeSucesso) {
    setOcupado(true);
    setAviso(null);
    try {
      await acao();
      await Promise.all([carregar(), recarregar()]);
      if (mensagemDeSucesso) setAviso(mensagemDeSucesso);
    } catch (e) {
      setAviso(e.message);
    } finally {
      setOcupado(false);
    }
  }

  async function baixar() {
    setOcupado(true);
    try {
      const link = await api.linkDeDownload(id);
      window.open(link.url, "_blank", "noopener");
    } catch (e) {
      setAviso(e.message);
    } finally {
      setOcupado(false);
    }
  }

  if (erro) return <aside className="painel"><p className="alerta alerta--erro">{erro}</p></aside>;
  if (!doc) return <aside className="painel painel--carregando" aria-busy="true">Abrindo documento…</aside>;

  const { permissoes } = doc;
  const podePublicar = permissoes.publicar && doc.status === "RASCUNHO";

  return (
    <aside className="painel" aria-label="Documento selecionado">
      <div className="painel__meta"><Situacao status={doc.status} /> · versão {versoes.length || 1}</div>
      <h2 className="painel__titulo">{doc.titulo}</h2>
      <p className="painel__sub">
        {[doc.cliente, doc.numeroProcesso && `Proc. ${doc.numeroProcesso}`, AREAS[doc.departamento]].filter(Boolean).join(" · ")}
      </p>

      <div className="painel__acoes">
        {podePublicar && (
          <button type="button" className="btn btn--escuro" disabled={ocupado}
            onClick={() => executar(() => api.publicar(id), "Documento publicado.")}>
            Publicar
          </button>
        )}
        {doc.arquivoNome && (
          <button type="button" className="btn btn--claro" disabled={ocupado} onClick={baixar}>Baixar arquivo</button>
        )}
        {permissoes.editar && (
          <>
            <button type="button" className="btn btn--claro" disabled={ocupado} onClick={() => setEditando(true)}>Editar</button>
            <button type="button" className="btn btn--claro" disabled={ocupado} onClick={() => seletorArquivo.current?.click()}>
              {doc.arquivoNome ? "Trocar arquivo" : "Enviar arquivo"}
            </button>
            <input ref={seletorArquivo} type="file" hidden
              onChange={(e) => {
                const arquivo = e.target.files?.[0];
                e.target.value = "";
                if (arquivo) executar(() => api.enviarArquivo(id, arquivo), "Arquivo guardado no cofre.");
              }} />
          </>
        )}
      </div>
      {aviso && <p className="painel__aviso" role="status">{aviso}</p>}
      <p className="painel__nota">
        {doc.arquivoNome
          ? `${doc.arquivoNome}: o download usa um link exclusivo que vale 10 minutos.`
          : "Ainda não há arquivo no cofre para este documento."}
      </p>

      {doc.conteudo && (
        <section className="painel__secao">
          <h3>Texto</h3>
          <p className="painel__texto">{doc.conteudo}</p>
        </section>
      )}

      <section className="painel__secao">
        <h3>Histórico de versões</h3>
        <ol className="versoes">
          {versoes.map((v, i) => (
            <li key={v.numero}>
              <span className="versoes__num">v{versoes.length - i}</span>
              <div>
                <div>{descreverVersao(v, versoes[i + 1])}</div>
                <small>{[v.autor, formatarData(v.data)].filter(Boolean).join(" · ")}</small>
              </div>
            </li>
          ))}
        </ol>
      </section>

      <section className="painel__secao">
        <h3>Quem pode acessar</h3>
        <ul className="acessos">
          <li>Estagiários: leem e editam enquanto for rascunho</li>
          <li>Advogados de {AREAS[doc.departamento]}: leem e publicam</li>
          <li>Sócios: leem todos os documentos</li>
        </ul>
        <p className="painel__voce">
          Você pode {[permissoes.ler && "ler", permissoes.editar && "editar", permissoes.publicar && "publicar"].filter(Boolean).join(", ") || "só ver o resumo"}.
        </p>
      </section>

      {editando && (
        <FormularioDocumento
          titulo="Editar documento"
          inicial={doc}
          aoFechar={() => setEditando(false)}
          aoSalvar={async (dados) => {
            await api.atualizar(id, dados);
            setEditando(false);
            await Promise.all([carregar(), recarregar()]);
            setAviso("Alterações salvas em uma nova versão.");
          }}
        />
      )}
    </aside>
  );
}
