package ec.edu.udla.ferreteria.modelo;

/**
 * Línea de una orden de compra sugerida.
 */
public class ItemCompra {

    private final Producto producto;
    private final int cantidad;

    public ItemCompra(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) {
            throw new IllegalArgumentException("Un ítem de compra necesita un producto y una cantidad mayor que 0.");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    /** @return cantidad × costo unitario */
    public double calcularSubtotal() {
        return cantidad * producto.getCostoUnitario();
    }

    /** @return espacio que ocupará en bodega, en dm³ */
    public double calcularEspacio() {
        return cantidad * producto.getEspacioUnitarioDm3();
    }

    @Override
    public String toString() {
        return String.format("%s %-34s %5d x $%6.2f = $%8.2f",
                producto.getCodigo(), producto.getNombre(), cantidad, producto.getCostoUnitario(), calcularSubtotal());
    }
}
