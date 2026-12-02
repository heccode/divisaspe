import { Link } from "react-router-dom";
import { useAuth } from "@/features/auth/AuthContext";
import { EstadoConsulta, PanelListado, Tabla, type Columna } from "@/shared/components";
import { dinero, fechaOperacion } from "@/shared/utils/format";
import { useConsulta } from "@/shared/utils/useConsulta";
import { ordenesApi } from "../api";
import { EstadoOrdenBadge } from "../components/EstadoOrdenBadge";
import type { Orden } from "../types";

const COLUMNAS: Columna<Orden>[] = [
  { titulo: "Creada", celda: (o) => fechaOperacion(o.fechaCreacion) },
  { titulo: "Envías", celda: (o) => `${dinero(o.importeOrigen)} ${o.monedaOrigen}` },
  { titulo: "Recibes", destacado: true, celda: (o) => `${dinero(o.importeFinal)} ${o.monedaDestino}` },
  { titulo: "Estado", celda: (o) => <EstadoOrdenBadge estado={o.estado} /> },
  {
    titulo: "",
    celda: (o) => (
      <span className="acciones-fila">
        {o.estado === "PENDIENTE_PAGO" && <Link to={`/ordenes/${o.id}/pago`}>Pagar</Link>}
        {o.estado === "PAGO_CONFIRMADO" && <Link to={`/ordenes/${o.id}/pago`}>Continuar</Link>}
        {o.estado === "COMPLETADA" && <Link to={`/ordenes/${o.id}/comprobante`}>Comprobante</Link>}
        <Link to={`/ordenes/${o.id}`}>Ver</Link>
      </span>
    ),
  },
];

export function OrdenesPage() {
  const { usuario } = useAuth();
  const { datos: ordenes, error, cargando, recargar } = useConsulta(
    () => ordenesApi.ordenes(usuario!.id),
    usuario !== null,
  );

  return (
    <PanelListado
      icono="bi-bag-check"
      id="t-ordenes"
      titulo="Mis órdenes"
      descripcion="Tus órdenes de cambio, de la más reciente a la más antigua."
      cargando={cargando}
      onActualizar={() => void recargar()}
    >
      <EstadoConsulta
        cargando={cargando}
        error={error}
        textoCarga="Cargando tus órdenes..."
        vacio={ordenes?.length === 0 && <>Todavía no creaste ninguna orden. <Link to="/ordenes/nueva">Crear una orden</Link></>}
      />
      {!cargando && ordenes && ordenes.length > 0 && <Tabla filas={ordenes} columnas={COLUMNAS} clave={(o) => o.id} />}
    </PanelListado>
  );
}
