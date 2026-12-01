import { SITUACOES } from "../formatos.js";

/** Ponto colorido + nome da situação, como no Harvey: a cor nunca aparece sozinha. */
export default function Situacao({ status }) {
  return (
    <span className={`situacao situacao--${status?.toLowerCase()}`}>
      <span className="situacao__ponto" aria-hidden="true" />
      {SITUACOES[status] ?? status}
    </span>
  );
}
