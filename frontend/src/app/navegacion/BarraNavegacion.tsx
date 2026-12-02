import { Link } from "react-router-dom";
import { MenuDesplegable } from "./MenuDesplegable";

export function BarraNavegacion() {
  return (
    <nav className="container topnav">
      <Link className="brand" to="/" aria-label="DivisaPE">
        <span className="brand-mark"><i className="bi bi-currency-exchange" /></span>
        <span className="brand-name">Divisa<span>PE</span></span>
      </Link>
      <MenuDesplegable />
    </nav>
  );
}
