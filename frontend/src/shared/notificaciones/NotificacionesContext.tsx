import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from "react";

interface NotificacionesValor {
  toast: (texto: string, error?: boolean) => void;
  exito: (titulo: string, texto: string) => void;
}

const NotificacionesContext = createContext<NotificacionesValor | null>(null);

export function NotificacionesProvider({ children }: { children: ReactNode }) {
  const [aviso, setAviso] = useState<{ texto: string; error: boolean } | null>(null);
  const [dialogo, setDialogo] = useState<{ titulo: string; texto: string } | null>(null);
  const temporizador = useRef<number>(undefined);
  const dialogoRef = useRef<HTMLDialogElement>(null);

  const toast = useCallback((texto: string, error = false) => {
    setAviso({ texto, error });
    window.clearTimeout(temporizador.current);
    temporizador.current = window.setTimeout(() => setAviso(null), 5000);
  }, []);

  const exito = useCallback((titulo: string, texto: string) => setDialogo({ titulo, texto }), []);

  useEffect(() => {
    const el = dialogoRef.current;
    if (dialogo && el && !el.open) el.showModal();
  }, [dialogo]);

  const valor = useMemo(() => ({ toast, exito }), [toast, exito]);

  return (
    <NotificacionesContext.Provider value={valor}>
      {children}
      {aviso && (
        <div className={"app-toast" + (aviso.error ? " err" : "")} role="status" aria-live="polite">
          {aviso.texto}
        </div>
      )}
      <dialog
        ref={dialogoRef}
        className="modal-app modal-exito"
        aria-labelledby="dlg-exito-titulo"
        onClose={() => setDialogo(null)}
      >
        <div className="modal-app-cuerpo text-center">
          <span className="exito-icono"><i className="bi bi-check-lg" /></span>
          <h2 id="dlg-exito-titulo">{dialogo?.titulo}</h2>
          <p className="hint">{dialogo?.texto}</p>
          <button type="button" className="btn btn-primary mt-3" onClick={() => dialogoRef.current?.close()}>
            Entendido
          </button>
        </div>
      </dialog>
    </NotificacionesContext.Provider>
  );
}

export function useNotificaciones(): NotificacionesValor {
  const ctx = useContext(NotificacionesContext);
  if (!ctx) throw new Error("useNotificaciones requiere NotificacionesProvider");
  return ctx;
}
