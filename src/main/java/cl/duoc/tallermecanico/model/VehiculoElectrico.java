package cl.duoc.tallermecanico.model;

/**
 * Vehículo Eléctrico.
 * Costo de mantención: base de $95.000; +25% si la batería no está certificada.
 */
public class VehiculoElectrico extends Vehiculo implements ConGarantiaExtendida {

    public static final String TIPO = "Eléctrico";
    private static final double COSTO_BASE = 95000;
    private static final double RECARGO = 0.25;

    private int autonomia;
    private boolean bateriaCertificada;
    private boolean garantiaExtendida;

    public VehiculoElectrico(String patente, String marca, String modelo, String vin, int anioFabricacion,
                             int autonomia, boolean bateriaCertificada, boolean garantiaExtendida) {
        super(patente, marca, modelo, vin, anioFabricacion);
        setAutonomia(autonomia);
        this.bateriaCertificada = bateriaCertificada;
        this.garantiaExtendida = garantiaExtendida;
    }

    public int getAutonomia() {
        return autonomia;
    }

    public void setAutonomia(int autonomia) {
        if (autonomia <= 0) {
            throw new IllegalArgumentException("La autonomía debe ser mayor que cero.");
        }
        this.autonomia = autonomia;
    }

    public boolean isBateriaCertificada() {
        return bateriaCertificada;
    }

    public void setBateriaCertificada(boolean bateriaCertificada) {
        this.bateriaCertificada = bateriaCertificada;
    }

    @Override
    public boolean isGarantiaExtendida() {
        return garantiaExtendida;
    }

    @Override
    public void setGarantiaExtendida(boolean garantiaExtendida) {
        this.garantiaExtendida = garantiaExtendida;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE;
        if (!bateriaCertificada) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
