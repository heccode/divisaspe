import type { ButtonHTMLAttributes } from "react";

interface Props extends ButtonHTMLAttributes<HTMLButtonElement> {
  cargando?: boolean;
}

export function BotonCarga({ cargando = false, className = "", disabled, children, ...resto }: Props) {
  return (
    <button className={`${className}${cargando ? " cargando" : ""}`} disabled={disabled || cargando} {...resto}>
      {children}
    </button>
  );
}
