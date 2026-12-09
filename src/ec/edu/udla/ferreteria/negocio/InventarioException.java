package ec.edu.udla.ferreteria.negocio;

/**
 * Excepción para las reglas del negocio que impiden una operación
 * (presupuesto agotado, bodega llena, código duplicado, producto caducado...).
 */
public class InventarioException extends Exception {

    private static final long serialVersionUID = 1L;

    public InventarioException(String mensaje) {
        super(mensaje);
    }
}
