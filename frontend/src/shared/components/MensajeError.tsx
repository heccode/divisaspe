export function MensajeError({ texto, className = "mt-0" }: { texto: string | null | undefined; className?: string }) {
  if (!texto) return null;
  return (
    <div className={`msg error ${className}`} role="alert">
      {texto}
    </div>
  );
}
