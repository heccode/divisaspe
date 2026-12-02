import { cotizacionesApi } from "@/features/cotizaciones/api";
import { useConsulta } from "@/shared/utils/useConsulta";
import { ComparacionPanel } from "../components/ComparacionPanel";
import { EvolucionPanel } from "../components/EvolucionPanel";
import { HistorialTasasPanel } from "../components/HistorialTasasPanel";
import { TasasDivisapePanel } from "../components/TasasDivisapePanel";
import { TasasOficialesPanel } from "../components/TasasOficialesPanel";

export function MercadoPage() {
  const { datos: ofrecidas, error, cargando } = useConsulta(cotizacionesApi.tasasOfrecidas);

  return (
    <div className="row g-4">
      <div className="col-12"><TasasOficialesPanel /></div>
      <div className="col-12"><TasasDivisapePanel datos={ofrecidas} error={error} cargando={cargando} /></div>
      <div className="col-12"><EvolucionPanel ofrecidas={ofrecidas} /></div>
      <div className="col-12"><HistorialTasasPanel /></div>
      <div className="col-12"><ComparacionPanel /></div>
    </div>
  );
}
