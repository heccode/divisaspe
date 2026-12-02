import type { ReactNode } from "react";

interface Props {
  icono: string;
  id: string;
  titulo: string;
  descripcion?: ReactNode;
  className?: string;
}

export function PanelTitulo({ icono, id, titulo, descripcion, className = "" }: Props) {
  return (
    <div className={`panel-title ${className}`}>
      <span className="step-icon"><i className={`bi ${icono}`} /></span>
      <div>
        <h2 id={id}>{titulo}</h2>
        {descripcion && <p className="hint">{descripcion}</p>}
      </div>
    </div>
  );
}
