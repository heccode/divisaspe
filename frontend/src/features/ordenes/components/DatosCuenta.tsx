import type { CuentaBancaria } from "@/features/bancos/types";

export const etiquetaCuenta = (c: CuentaBancaria) =>
  `${c.banco.nombre} · ${c.moneda} · ${c.numeroCuenta} · ${c.titular}`;

export function DatosCuenta({ cuenta }: { cuenta: CuentaBancaria }) {
  return (
    <>
      {cuenta.banco.nombre} {cuenta.moneda}
      <span className="hint d-block">{cuenta.numeroCuenta} · CCI {cuenta.cci}</span>
      <span className="hint d-block">{cuenta.titular}</span>
    </>
  );
}
