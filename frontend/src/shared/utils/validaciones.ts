export const PATRON_EMAIL = /^[^\s@]+@[^\s@]+$/;
export const PATRON_RUC = /^\d{11}$/;

export const MENSAJE_EMAIL = "Revisa el correo, no parece válido.";
export const MENSAJE_RUC = "El RUC debe tener 11 dígitos, solo números.";
export const LARGO_MINIMO_PASSWORD = 8;
export const LARGO_MAXIMO_PASSWORD = 72;

export function validarPassword(valor: string, mensaje: string): true | string {
  return valor.length >= LARGO_MINIMO_PASSWORD && valor.length <= LARGO_MAXIMO_PASSWORD ? true : mensaje;
}
