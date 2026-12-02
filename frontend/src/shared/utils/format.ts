// JSON.parse descarta los ceros finales (340.10 pasa a 340.1); se fuerzan 2 decimales.
export const dinero = (valor: number | string): string => Number(valor).toFixed(2);

const MESES = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "set", "oct", "nov", "dic"];

// "2026-12-02" -> "2 dic 2026". Se interpreta sin zona horaria para no desfasar el dia.
export const fechaCorta = (fecha: string | null | undefined): string => {
  if (!fecha) return "-";
  const [anio, mes, dia] = fecha.slice(0, 10).split("-").map(Number);
  if (!anio || !mes || !dia) return fecha;
  return `${dia} ${MESES[mes - 1]} ${anio}`;
};

// "2026-12-02T17:33:12.017" -> "2 dic 2026, 17:33"
export const fechaHora = (iso: string): string => {
  const f = new Date(iso);
  if (Number.isNaN(f.getTime())) return iso;
  const hora = `${String(f.getHours()).padStart(2, "0")}:${String(f.getMinutes()).padStart(2, "0")}`;
  return `${f.getDate()} ${MESES[f.getMonth()]} ${f.getFullYear()}, ${hora}`;
};

export const fechaOperacion = fechaHora;
