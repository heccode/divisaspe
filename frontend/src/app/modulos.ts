import { moduloAdministracion } from "@/features/administracion/modulo";
import { moduloAuth } from "@/features/auth/modulo";
import { moduloBancos } from "@/features/bancos/modulo";
import { moduloComprobantes } from "@/features/comprobantes/modulo";
import { moduloCotizaciones } from "@/features/cotizaciones/modulo";
import { moduloLiquidacion } from "@/features/liquidacion/modulo";
import { moduloMercado } from "@/features/mercado/modulo";
import { moduloNotificaciones } from "@/features/notificaciones/modulo";
import { moduloOrdenes } from "@/features/ordenes/modulo";
import { moduloPagos } from "@/features/pagos/modulo";
import { moduloReportes } from "@/features/reportes/modulo";
import { moduloUsuarios } from "@/features/usuarios/modulo";
import type { ItemMenu, ModuloApp, RutaApp } from "./modulo";

export const modulos: ModuloApp[] = [
  moduloOrdenes,
  moduloMercado,
  moduloCotizaciones,
  moduloAuth,
  moduloUsuarios,
  moduloBancos,
  moduloPagos,
  moduloComprobantes,
  moduloLiquidacion,
  moduloNotificaciones,
  moduloReportes,
  moduloAdministracion,
];

export const rutasApp: RutaApp[] = modulos.flatMap((m) => m.rutas);

export const itemsMenu: ItemMenu[] = modulos
  .flatMap((m) => m.menu ?? [])
  .sort((a, b) => a.grupo - b.grupo || a.orden - b.orden);
