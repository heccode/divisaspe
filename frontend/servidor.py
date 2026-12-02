import os
import sys
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), "dist")


class Manejador(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=RAIZ, **kwargs)

    def do_GET(self):
        self._rutear()
        super().do_GET()

    def do_HEAD(self):
        self._rutear()
        super().do_HEAD()

    # Las rutas de la aplicacion (/perfil, /historial...) las resuelve React Router: se entrega index.html.
    def _rutear(self):
        ruta = self.path.split("?")[0].split("#")[0]
        if not os.path.isfile(os.path.join(RAIZ, ruta.lstrip("/"))):
            self.path = "/index.html"

    def end_headers(self):
        self.send_header("Cache-Control", "no-cache")
        super().end_headers()

    def log_message(self, *args):
        pass


if __name__ == "__main__":
    puerto = int(sys.argv[1]) if len(sys.argv) > 1 else 5500
    ThreadingHTTPServer(("", puerto), Manejador).serve_forever()
