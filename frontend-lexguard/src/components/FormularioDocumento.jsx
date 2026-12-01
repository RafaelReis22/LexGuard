import { useEffect, useRef, useState } from "react";
import { AREAS } from "../formatos.js";

/** Janela de criação e edição de peça. `inicial` vazio = peça nova. */
export default function FormularioDocumento({ titulo, inicial, departamentoPadrao, aoSalvar, aoFechar }) {
  const [dados, setDados] = useState({
    titulo: inicial?.titulo ?? "",
    departamento: inicial?.departamento ?? departamentoPadrao ?? "TRABALHISTA",
    cliente: inicial?.cliente ?? "",
    numeroProcesso: inicial?.numeroProcesso ?? "",
    conteudo: inicial?.conteudo ?? "",
  });
  const [erro, setErro] = useState(null);
  const [salvando, setSalvando] = useState(false);
  const primeiroCampo = useRef(null);

  useEffect(() => {
    primeiroCampo.current?.focus();
    const fecharNoEsc = (e) => e.key === "Escape" && aoFechar();
    window.addEventListener("keydown", fecharNoEsc);
    return () => window.removeEventListener("keydown", fecharNoEsc);
  }, [aoFechar]);

  const mudar = (campo) => (e) => setDados((d) => ({ ...d, [campo]: e.target.value }));

  async function enviar(e) {
    e.preventDefault();
    if (!dados.titulo.trim()) {
      setErro("Informe o título.");
      return;
    }
    setSalvando(true);
    setErro(null);
    try {
      await aoSalvar(dados);
    } catch (falha) {
      setErro(falha.message);
      setSalvando(false);
    }
  }

  return (
    <div className="janela-fundo" onMouseDown={(e) => e.target === e.currentTarget && aoFechar()}>
      <form className="janela" role="dialog" aria-modal="true" aria-labelledby="janela-titulo" onSubmit={enviar}>
        <h2 id="janela-titulo">{titulo}</h2>
        {erro && <p className="alerta alerta--erro" role="alert">{erro}</p>}
        <label className="campo">
          <span>Título</span>
          <input ref={primeiroCampo} value={dados.titulo} onChange={mudar("titulo")} maxLength={200} required />
        </label>
        <div className="campo-linha">
          <label className="campo">
            <span>Área</span>
            <select value={dados.departamento} onChange={mudar("departamento")}>
              {Object.entries(AREAS).map(([valor, rotulo]) => (
                <option key={valor} value={valor}>{rotulo}</option>
              ))}
            </select>
          </label>
          <label className="campo">
            <span>Nº do processo <em>opcional</em></span>
            <input value={dados.numeroProcesso} onChange={mudar("numeroProcesso")} maxLength={40} placeholder="0000000-00.0000.0.00.0000" />
          </label>
        </div>
        <label className="campo">
          <span>Cliente <em>opcional</em></span>
          <input value={dados.cliente} onChange={mudar("cliente")} maxLength={200} />
        </label>
        <label className="campo">
          <span>Texto da peça</span>
          <textarea value={dados.conteudo} onChange={mudar("conteudo")} rows={8} />
        </label>
        <div className="janela__acoes">
          <button type="button" className="btn btn--claro" onClick={aoFechar}>Cancelar</button>
          <button type="submit" className="btn btn--escuro" disabled={salvando}>
            {salvando ? "Salvando…" : "Salvar"}
          </button>
        </div>
      </form>
    </div>
  );
}
