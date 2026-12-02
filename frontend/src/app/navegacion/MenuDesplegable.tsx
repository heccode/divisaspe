import { useEffect, useRef, useState, type KeyboardEvent } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "@/features/auth/AuthContext";
import { useNotificaciones } from "@/shared/notificaciones/NotificacionesContext";
import { itemsMenu } from "../modulos";

// Menu desplegable de navegacion: las opciones dependen de si hay sesion iniciada.
export function MenuDesplegable() {
  const { usuario, cerrarSesion } = useAuth();
  const { toast } = useNotificaciones();
  const navegar = useNavigate();
  const [abierto, setAbierto] = useState(false);
  const contenedor = useRef<HTMLDivElement>(null);
  const boton = useRef<HTMLButtonElement>(null);
  const panel = useRef<HTMLUListElement>(null);

  const visibles = itemsMenu.filter((i) => i.visible === "todos" || (i.visible === "autenticado") === (usuario !== null));

  useEffect(() => {
    const alPulsarFuera = (ev: MouseEvent) => {
      if (contenedor.current && !contenedor.current.contains(ev.target as Node)) setAbierto(false);
    };
    document.addEventListener("click", alPulsarFuera);
    return () => document.removeEventListener("click", alPulsarFuera);
  }, []);

  const elementos = () => [...(panel.current?.querySelectorAll<HTMLElement>(".menu-item") ?? [])];

  const abrir = (valor: boolean, enfocar = false) => {
    setAbierto(valor);
    if (valor && enfocar) setTimeout(() => elementos()[0]?.focus(), 0);
  };

  const alTeclearBoton = (ev: KeyboardEvent) => {
    if (ev.key === "ArrowDown") {
      ev.preventDefault();
      abrir(true, true);
    }
  };

  const alTeclearPanel = (ev: KeyboardEvent) => {
    const lista = elementos();
    const i = lista.indexOf(document.activeElement as HTMLElement);
    if (ev.key === "ArrowDown") { ev.preventDefault(); lista[(i + 1) % lista.length]?.focus(); }
    else if (ev.key === "ArrowUp") { ev.preventDefault(); lista[(i - 1 + lista.length) % lista.length]?.focus(); }
    else if (ev.key === "Escape") { abrir(false); boton.current?.focus(); }
    else if (ev.key === "Tab") abrir(false);
  };

  const salir = async () => {
    setAbierto(false);
    await cerrarSesion();
    navegar("/");
    toast("Cerraste sesión.");
  };

  const filas = visibles.flatMap((item, i) => {
    const separador = i > 0 && visibles[i - 1].grupo !== item.grupo;
    const nodos = [];
    if (separador) nodos.push(<li key={`sep-${item.to}`} className="menu-sep" role="separator" />);
    nodos.push(
      <li key={item.to} role="none">
        <NavLink to={item.to} end={item.to === "/"} className="menu-item" role="menuitem" onClick={() => setAbierto(false)}>
          <i className={`bi ${item.icono}`} />
          <span>{item.texto}</span>
        </NavLink>
      </li>,
    );
    return nodos;
  });

  return (
    <div className="nav-acciones menu" ref={contenedor}>
      <button
        ref={boton}
        type="button"
        className={"nav-btn nav-btn-ghost" + (abierto ? " abierto" : "")}
        aria-haspopup="menu"
        aria-expanded={abierto}
        onClick={() => abrir(!abierto)}
        onKeyDown={alTeclearBoton}
      >
        <i className={`bi ${usuario ? "bi-person-circle" : "bi-list"}`} />
        <span>{usuario ? usuario.nombre.split(" ")[0] : "Menú"}</span>
        <i className="bi bi-chevron-down menu-flecha" />
      </button>
      <ul className="menu-panel" role="menu" ref={panel} hidden={!abierto} onKeyDown={alTeclearPanel}>
        {filas}
        {usuario && (
          <>
            <li className="menu-sep" role="separator" />
            <li role="none">
              <button type="button" className="menu-item menu-item-salir" role="menuitem" onClick={() => void salir()}>
                <i className="bi bi-box-arrow-right" />
                <span>Cerrar sesión</span>
              </button>
            </li>
          </>
        )}
      </ul>
    </div>
  );
}
