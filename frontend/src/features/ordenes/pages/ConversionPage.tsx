import { TipoCambioPanel } from "@/features/mercado/components/TipoCambioPanel";
import { ConversorPanel } from "../components/ConversorPanel";

export function ConversionPage() {
  return (
    <div className="row g-4">
      <div className="col-lg-7"><ConversorPanel /></div>
      <div className="col-lg-5"><TipoCambioPanel /></div>
    </div>
  );
}
