import type { Moneda } from "@/shared/types/comun";
import { TEXTO_MONEDA } from "../textos";
import type { CuentaBancaria } from "../types";

const MONEDAS: Moneda[] = ["USD", "PEN"];

function TarjetaCuenta({ c }: { c: CuentaBancaria }) {
  const datos: [string, string][] = [["Cuenta", c.numeroCuenta], ["CCI", c.cci], ["Titular", c.titular]];
  return (
    <article className="cuenta-banco">
      <div className="cuenta-banco-cab">
        <strong>{c.banco.nombre}</strong>
        <span className={`moneda-etiqueta moneda-${c.moneda}`}>{c.moneda === "USD" ? "Dólares · USD" : "Soles · PEN"}</span>
      </div>
      <dl className="cuenta-banco-datos">
        {datos.map(([k, v]) => (
          <div key={k}><dt>{k}</dt><dd>{v}</dd></div>
        ))}
      </dl>
    </article>
  );
}

export function ListaCuentas({ cuentas }: { cuentas: CuentaBancaria[] }) {
  if (cuentas.length === 0) {
    return (
      <div className="lista-cuentas" aria-live="polite">
        <p className="estado">Todavía no has agregado cuentas para este uso.</p>
      </div>
    );
  }
  return (
    <div className="lista-cuentas" aria-live="polite">
      {MONEDAS.map((m) => {
        const delGrupo = cuentas.filter((c) => c.moneda === m);
        if (delGrupo.length === 0) return null;
        return (
          <div className="grupo-moneda" key={m}>
            <h3>{TEXTO_MONEDA[m]}</h3>
            {delGrupo.map((c) => <TarjetaCuenta key={c.id} c={c} />)}
          </div>
        );
      })}
    </div>
  );
}
