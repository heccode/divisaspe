import { PanelTitulo } from "@/shared/components";
import type { TasasOfrecidas } from "@/features/cotizaciones/types";
import { AvisoFrescura } from "./AvisoFrescura";
import { fechaCorta } from "@/shared/utils/format";

const tasa = (v: number) => v.toFixed(3);
const importe = (v: number) => v.toLocaleString("es-PE", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

export function TasasDivisapePanel({ datos, error, cargando }: {
  datos: TasasOfrecidas | null;
  error: string | null;
  cargando: boolean;
}) {
  return (
    <section className="card panel h-100" aria-labelledby="t-divisape">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-shop"
          id="t-divisape"
          titulo="Tasa oficial y tasa de DivisaPE"
          descripcion="DivisaPE compra un poco por debajo y vende un poco por encima de la tasa oficial. Es una casa de cambio simulada."
        />
        <div className={"estado" + (error ? " error" : "")} aria-live="polite">
          {cargando ? "Calculando las tasas..." : error}
        </div>
        {datos && !cargando && (
          <>
            <div className="table-responsive">
              <table className="table tabla-mercado align-middle mb-0">
                <thead>
                  <tr><th /><th>Oficial (BCRP)</th><th>DivisaPE</th><th>Margen</th></tr>
                </thead>
                <tbody>
                  <tr>
                    <th scope="row">Compra de dólares</th>
                    <td>{tasa(datos.oficialCompra)}</td>
                    <td className="destacado">{tasa(datos.ofrecidaCompra)}</td>
                    <td>-{datos.margenCompraPct.toFixed(2)} %</td>
                  </tr>
                  <tr>
                    <th scope="row">Venta de dólares</th>
                    <td>{tasa(datos.oficialVenta)}</td>
                    <td className="destacado">{tasa(datos.ofrecidaVenta)}</td>
                    <td>+{datos.margenVentaPct.toFixed(2)} %</td>
                  </tr>
                </tbody>
              </table>
            </div>
            <AvisoFrescura tasa={{ origen: datos.origenDato, desactualizada: datos.desactualizada, aviso: datos.advertencia }} />
            <ul className="leyenda">
              <li>Tasa oficial al <strong>{fechaCorta(datos.fechaReferencia)}</strong>, fuente {datos.fuenteOficial}.</li>
              <li>Comisión: <strong>{datos.comisionPct.toFixed(2)} %</strong> del monto, con un mínimo por moneda.</li>
              {datos.limites.map((l) => (
                <li key={l.moneda}>
                  {l.moneda}: de <strong>{importe(l.minimo)}</strong> a <strong>{importe(l.maximo)}</strong> por operación; comisión mínima {importe(l.comisionMinima)}.
                </li>
              ))}
            </ul>
          </>
        )}
      </div>
    </section>
  );
}
