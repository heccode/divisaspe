# Frontend DivisaPE

React 19 + TypeScript + Vite, con React Router, React Hook Form, Bootstrap 5.3 (npm), Context API y Recharts (reservado para estadisticas). Las conversiones y cotizaciones son referenciales (operacion simulada).

## Ejecucion

```bash
./scripts/iniciar.sh                  # MySQL + backend :8080 + frontend :5500 (instala dependencias si faltan)
cd frontend && npm run dev            # solo el frontend, en http://localhost:5500
npm run build                         # tsc + vite build -> dist/
npm run typecheck
```

La URL del backend sale de `window.DIVISAPE_API` (`public/config.js`, que en el contenedor escribe `entrypoint.sh` desde `API_URL`) o, en desarrollo, de `VITE_API_URL` (por defecto `http://localhost:8080`). `servidor.py` sirve `dist/` con salida a `index.html` para las rutas de la SPA.

## Estructura (`src/`)

| Carpeta | Contenido |
|---------|-----------|
| `app/` | Router, registro de modulos (`modulos.ts`), layouts y navegacion |
| `features/<dominio>/` | `types.ts`, `api.ts`, `components/`, `pages/` y `modulo.tsx` (rutas y menu del dominio) |
| `shared/` | Cliente HTTP (`api/client.ts`), componentes, notificaciones, utilidades de formato y validacion |
| `config/` | Variables de entorno |
| `styles/app.css` | Tema propio sobre Bootstrap |

Dominios con pantallas: `auth`, `usuarios`, `ordenes` (conversion e historial), `bancos`, `mercado`, `cotizaciones`, `divisas`. Dominios preparados sin pantallas: `pagos`, `liquidacion`, `notificaciones`, `reportes`, `administracion`. Para agregar una pantalla se crea la pagina en su dominio y se declara en el `modulo` correspondiente.

## Rutas

`/` (publica), `/historial`, `/perfil`, `/cuentas-bancarias` (requieren sesion), `/iniciar-sesion`, `/registro`, `/recuperar`, `/restablecer` (solo sin sesion) y `/verificar-correo`.
