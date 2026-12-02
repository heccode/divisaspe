import type { ReactNode, SelectHTMLAttributes } from "react";
import type { UseFormRegisterReturn } from "react-hook-form";

interface Props extends Omit<SelectHTMLAttributes<HTMLSelectElement>, "id" | "name" | "onChange" | "onBlur" | "ref"> {
  id: string;
  etiqueta: string;
  registro: UseFormRegisterReturn;
  children: ReactNode;
  claseSelect?: string;
}

export function CampoSelect({ id, etiqueta, registro, children, claseSelect = "", ...resto }: Props) {
  return (
    <div className="form-floating">
      <select id={id} className={`form-select ${claseSelect}`} {...resto} {...registro}>
        {children}
      </select>
      <label htmlFor={id}>{etiqueta}</label>
    </div>
  );
}
