import { useEffect, useRef, type ReactNode } from "react";

interface Props {
  abierto: boolean;
  titulo: string;
  tituloId: string;
  onCerrar: () => void;
  children: ReactNode;
}

// Modal nativo <dialog>: el cierre con Esc o el boton avisa al padre para mantener el estado sincronizado.
export function Modal({ abierto, titulo, tituloId, onCerrar, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    if (abierto && !el.open) el.showModal();
    if (!abierto && el.open) el.close();
  }, [abierto]);

  return (
    <dialog ref={ref} className="modal-app" aria-labelledby={tituloId} onClose={onCerrar}>
      {abierto && (
        <>
          <div className="modal-app-cabecera">
            <h2 id={tituloId}>{titulo}</h2>
            <button type="button" className="btn-close" aria-label="Cerrar" onClick={onCerrar} />
          </div>
          {children}
        </>
      )}
    </dialog>
  );
}
