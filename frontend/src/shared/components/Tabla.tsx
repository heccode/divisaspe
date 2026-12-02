import type { ReactNode } from "react";

export interface Columna<T> {
  titulo: string;
  celda: (fila: T) => ReactNode;
  destacado?: boolean;
}

interface Props<T> {
  filas: T[];
  columnas: Columna<T>[];
  clave: (fila: T) => string | number;
}

// Tabla de datos adaptable: en pantallas angostas se desplaza horizontalmente.
export function Tabla<T>({ filas, columnas, clave }: Props<T>) {
  return (
    <div className="table-responsive">
      <table className="table tabla-mercado align-middle mb-0">
        <thead>
          <tr>{columnas.map((c) => <th key={c.titulo}>{c.titulo}</th>)}</tr>
        </thead>
        <tbody>
          {filas.map((f) => (
            <tr key={clave(f)}>
              {columnas.map((c) => <td key={c.titulo} className={c.destacado ? "destacado" : undefined}>{c.celda(f)}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
