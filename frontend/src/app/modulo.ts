import type { ReactNode } from "react";

export interface ConfigHero {
  eyebrow: string;
  titulo: string;
  // El hero completo (con aviso referencial) solo se usa en la pagina principal.
  principal?: boolean;
}

export type Acceso = "publica" | "protegida" | "anonima";
export type Disposicion = "principal" | "acceso";

export interface RutaApp {
  path: string;
  element: ReactNode;
  disposicion: Disposicion;
  acceso: Acceso;
  hero?: ConfigHero;
}

export interface ItemMenu {
  to: string;
  icono: string;
  texto: string;
  visible: "todos" | "anonimo" | "autenticado";
  grupo: number;
  orden: number;
}

// Cada dominio funcional publica sus rutas y entradas de menu mediante un modulo.
export interface ModuloApp {
  rutas: RutaApp[];
  menu?: ItemMenu[];
}
