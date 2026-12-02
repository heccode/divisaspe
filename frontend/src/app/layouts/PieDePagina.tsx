export function PieDePagina({ oscuro = false }: { oscuro?: boolean }) {
  return (
    <footer className={"site-footer" + (oscuro ? " site-footer-dark" : "")}>
      DivisaPE · Datos del BCRP, montos solo referenciales.
    </footer>
  );
}
