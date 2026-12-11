package cl.duoc.tallermecanico.model;

/**
 * Vehículo a Combustión.
 * Costo de mantención: base de $75.000; +15% si la cilindrada supera los 2000 cc.
 */
public class VehiculoCombustion extends Vehiculo {

    public static final String TIPO = "Combustión";
    private static final double COSTO_BASE = 75000;
    private static final double RECARGO = 0.15;

    private int cilindrada;
    private String tipoCombustible;

    public VehiculoCombustion(String patente, String marca, String modelo, String vin, int anioFabricacion,
                              int cilindrada, String tipoCombustible) {
        super(patente, marca, modelo, vin, anioFabricacion);
        setCilindrada(cilindrada);
        setTipoCombustible(tipoCombustible);
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        if (cilindrada <= 0) {
            throw new IllegalArgumentException("La cilindrada (cc) debe ser mayor que cero.");
        }
        this.cilindrada = cilindrada;
    }

    public String getTipoCombustible() {
        return tipoCombustible;
    }

    public void setTipoCombustible(String tipoCombustible) {
        if (tipoCombustible == null || tipoCombustible.isBlank()) {
            throw new IllegalArgumentException("El tipo de combustible no puede estar vacío (ej. Bencina, Diésel).");
        }
        this.tipoCombustible = tipoCombustible.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE;
        if (cilindrada > 2000) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
