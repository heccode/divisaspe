import type { ReactNode } from "react";
import { BotonCarga } from "./BotonCarga";
import { PanelTitulo } from "./PanelTitulo";

interface Props {
  icono: string;
  id: string;
  titulo: string;
  descripcion: ReactNode;
  cargando: boolean;
  onActualizar: () => void;
  children: ReactNode;
}

// Panel de un listado propio del usuario: titulo, boton para actualizar y contenido.
export function PanelListado({ icono, id, titulo, descripcion, cargando, onActualizar, children }: Props) {
  return (
    <section className="card panel" aria-labelledby={id}>
      <div className="card-body">
        <div className="panel-head">
          <PanelTitulo icono={icono} id={id} titulo={titulo} descripcion={descripcion} />
          <BotonCarga type="button" className="btn btn-outline-secondary btn-sm" cargando={cargando} onClick={onActualizar}>
            <i className="bi bi-arrow-clockwise" /> Actualizar
          </BotonCarga>
        </div>
        {children}
      </div>
    </section>
  );
}
