package ec.edu.udla.ferreteria.modelo;

/**
 * Proveedor que abastece a la ferretería.
 * El tiempo de entrega se usa para calcular el punto de reorden de cada producto.
 */
public class Proveedor {

    private String ruc;
    private String nombre;
    private String telefono;
    private int tiempoEntregaDias;

    /**
     * Crea un proveedor validando todos sus datos.
     *
     * @param ruc               RUC de 13 dígitos
     * @param nombre            razón social
     * @param telefono          teléfono de contacto
     * @param tiempoEntregaDias días que tarda en entregar un pedido (1 a 60)
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Proveedor(String ruc, String nombre, String telefono, int tiempoEntregaDias) {
        setRuc(ruc);
        setNombre(nombre);
        setTelefono(telefono);
        setTiempoEntregaDias(tiempoEntregaDias);
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        if (ruc == null || !ruc.trim().matches("\\d{13}")) {
            throw new IllegalArgumentException("El RUC debe tener exactamente 13 dígitos.");
        }
        this.ruc = ruc.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del proveedor es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    public int getTiempoEntregaDias() {
        return tiempoEntregaDias;
    }

    public void setTiempoEntregaDias(int tiempoEntregaDias) {
        if (tiempoEntregaDias < 1 || tiempoEntregaDias > 60) {
            throw new IllegalArgumentException("El tiempo de entrega debe estar entre 1 y 60 días.");
        }
        this.tiempoEntregaDias = tiempoEntregaDias;
    }

    @Override
    public String toString() {
        return nombre + " (RUC " + ruc + ", entrega en " + tiempoEntregaDias + " días)";
    }
}
