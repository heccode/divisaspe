import { useEffect, useRef, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { ApiError } from "@/shared/api/client";
import { authApi } from "../api";
import { useAuth } from "../AuthContext";

type Resultado = { exito: boolean; titulo: string; texto: string };

export function VerificarCorreoPage() {
  const [params, setParams] = useSearchParams();
  const { usuario, actualizarUsuario } = useAuth();
  const [resultado, setResultado] = useState<Resultado | null>(null);
  // Un token de un solo uso no puede enviarse dos veces (StrictMode ejecuta los efectos dos veces en desarrollo).
  const token = useRef(params.get("token"));
  const iniciado = useRef(false);
  const conSesion = useRef(usuario !== null);

  useEffect(() => {
    setParams({}, { replace: true });
    if (iniciado.current) return;
    iniciado.current = true;
    if (!token.current) {
      setResultado({
        exito: false,
        titulo: "Enlace incompleto",
        texto: "Abre el enlace completo que te enviamos o pide uno nuevo desde tu perfil.",
      });
      return;
    }
    authApi
      .confirmarCorreo(token.current)
      .then(async () => {
        if (conSesion.current) {
          try { actualizarUsuario(await authApi.yo()); } catch { /* el perfil se actualizara al abrirlo */ }
        }
        setResultado({ exito: true, titulo: "Correo verificado", texto: "Tu cuenta quedó activa." });
      })
      .catch((e: unknown) =>
        setResultado({
          exito: false,
          titulo: "No pudimos verificar el correo",
          texto: e instanceof ApiError ? e.message : "Inténtalo de nuevo.",
        }),
      );
  }, [setParams, actualizarUsuario]);

  const destino = usuario ? "/perfil" : "/iniciar-sesion";
  const etiqueta = usuario ? (resultado?.exito === false ? "Pedir un enlace nuevo" : "Ir a mi perfil") : "Iniciar sesión";

  return (
    <section className="card panel auth-card" aria-labelledby="t-ver">
      <div className="card-body text-center">
        <span className="step-icon mb-3">
          <i className={`bi ${resultado ? (resultado.exito ? "bi-check-circle" : "bi-x-circle") : "bi-hourglass-split"}`} />
        </span>
        <h1 id="t-ver" className="auth-titulo">{resultado?.titulo ?? "Verificando tu correo"}</h1>
        <p className="hint mb-4">{resultado?.texto ?? "Un momento, estamos confirmando tu enlace."}</p>
        {resultado && <Link className="btn btn-primary btn-lg" to={destino}>{etiqueta}</Link>}
      </div>
    </section>
  );
}
