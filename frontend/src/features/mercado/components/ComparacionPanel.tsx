import { PanelTitulo } from "@/shared/components";
import { useConsulta } from "@/shared/utils/useConsulta";
import { mercadoApi } from "../api";
import { fechaCorta } from "@/shared/utils/format";

const tasa = (v: number) => v.toFixed(3);
const signo = (v: number, decimales: number) => (v > 0 ? "+" : "") + v.toFixed(decimales);

export function ComparacionPanel() {
  const { datos, error, cargando } = useConsulta(() => mercadoApi.comparacion());

  return (
    <section className="card panel" aria-labelledby="t-comparacion">
      <div className="card-body">
        <PanelTitulo
          className="mb-3"
          icono="bi-intersect"
          id="t-comparacion"
          titulo="Comparación de fuentes"
          descripcion="Tasa del Tesoro de EE. UU. frente a la del BCRP en las fechas en que ambas se pueden comparar (último año)."
        />
        <div className={"estado" + (error ? " error" : "")} aria-live="polite">
          {cargando ? "Comparando las fuentes..." : error}
        </div>
        {datos && !cargando && (
          <>
            {!datos.actualizado && <div className="estado error mb-2">No se pudo actualizar alguna fuente; se muestran los datos guardados.</div>}
            {datos.filas.length === 0 ? (
              <div className="estado">No hay fechas comparables en este periodo.</div>
            ) : (
              <div className="table-responsive">
                <table className="table tabla-mercado align-middle mb-0">
                  <thead>
                    <tr>
                      <th>Fecha (Tesoro)</th><th>Tesoro</th><th>BCRP compra</th><th>BCRP venta</th>
                      <th>BCRP punto medio</th><th>Diferencia</th><th>%</th>
                    </tr>
                  </thead>
                  <tbody>
                    {datos.filas.map((f) => (
                      <tr key={f.fechaTesoro}>
                        <td>
                          {fechaCorta(f.fechaTesoro)}
                          {!f.mismaFecha && <span className="hint d-block">BCRP del {fechaCorta(f.fechaBcrp)}</span>}
                        </td>
                        <td>{tasa(f.tasaTesoro)}</td>
                        <td>{tasa(f.bcrpCompra)}</td>
                        <td>{tasa(f.bcrpVenta)}</td>
                        <td>{f.bcrpPuntoMedio.toFixed(4)}</td>
                        <td className="destacado">{signo(f.diferencia, 4)}</td>
                        <td>{signo(f.diferenciaPorcentual, 2)} %</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            <p className="hint mt-3 mb-0">{datos.nota}</p>
          </>
        )}
      </div>
    </section>
  );
}
