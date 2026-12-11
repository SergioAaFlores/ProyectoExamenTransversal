package cl.duoc.tallermecanico.model;

/**
 * Datos comunes de todos los vehículos registrados en el taller mecánico.
 */
public abstract class Vehiculo {

    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private String vin;
    private int anioFabricacion;

    protected Vehiculo(String patente, String marca, String modelo, String vin, int anioFabricacion) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setVin(vin);
        setAnioFabricacion(anioFabricacion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("La patente no puede estar vacía.");
        }
        String limpia = patente.trim().toUpperCase();
        if (limpia.length() < 5 || limpia.length() > 10) {
            throw new IllegalArgumentException("La patente debe tener entre 5 y 10 caracteres.");
        }
        this.patente = limpia;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        if (vin == null || vin.isBlank()) {
            throw new IllegalArgumentException("El número VIN no puede estar vacío.");
        }
        String limpio = vin.trim().toUpperCase();
        if (limpio.length() != 17) {
            throw new IllegalArgumentException("El número VIN debe tener exactamente 17 caracteres.");
        }
        this.vin = limpio;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 1990 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1990 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    /** @return "Eléctrico" o "Combustión". */
    public abstract String getTipo();

    /** @return costo de mantención en pesos chilenos. */
    public abstract double calcularCostoMantencion();
}
