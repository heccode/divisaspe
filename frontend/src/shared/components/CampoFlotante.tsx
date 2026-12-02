import type { InputHTMLAttributes, ReactNode } from "react";
import type { UseFormRegisterReturn } from "react-hook-form";

interface Props extends Omit<InputHTMLAttributes<HTMLInputElement>, "id" | "name" | "onChange" | "onBlur" | "ref"> {
  id: string;
  etiqueta: string;
  registro: UseFormRegisterReturn;
  ayuda?: ReactNode;
  claseInput?: string;
}

// Campo con etiqueta flotante de Bootstrap enlazado a React Hook Form.
export function CampoFlotante({ id, etiqueta, registro, ayuda, claseInput = "", placeholder, ...resto }: Props) {
  const campo = (
    <div className="form-floating">
      <input id={id} className={`form-control ${claseInput}`} placeholder={placeholder ?? etiqueta} {...resto} {...registro} />
      <label htmlFor={id}>{etiqueta}</label>
    </div>
  );
  if (!ayuda) return campo;
  return (
    <div>
      {campo}
      <div className="form-text">{ayuda}</div>
    </div>
  );
}
