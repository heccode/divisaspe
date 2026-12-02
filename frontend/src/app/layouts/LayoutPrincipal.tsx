import { Outlet, useMatches } from "react-router-dom";
import { BarraNavegacion } from "../navegacion/BarraNavegacion";
import type { ConfigHero } from "../modulo";
import { PieDePagina } from "./PieDePagina";

export function LayoutPrincipal() {
  const hero = useMatches()
    .map((m) => (m.handle as { hero?: ConfigHero } | undefined)?.hero)
    .findLast((h) => h !== undefined);

  return (
    <>
      <header className={"hero" + (hero?.principal ? "" : " hero-compacto")}>
        <BarraNavegacion />
        {hero && (
          <div className="container hero-body">
            <p className="eyebrow">{hero.eyebrow}</p>
            <h1>{hero.titulo}</h1>
            {hero.principal && (
              <p className="aviso">
                <i className="bi bi-info-circle" />
                <span>
                  Los montos son <strong>referenciales</strong> y se calculan con el tipo de cambio publicado por el BCRP.
                  Pueden diferir de los aplicados por tu entidad financiera.
                </span>
              </p>
            )}
          </div>
        )}
      </header>
      <main className="container main-wrap">
        <Outlet />
      </main>
      <PieDePagina />
    </>
  );
}
