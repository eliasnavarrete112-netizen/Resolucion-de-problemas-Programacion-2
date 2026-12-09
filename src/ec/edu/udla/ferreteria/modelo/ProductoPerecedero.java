package ec.edu.udla.ferreteria.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Producto con fecha de caducidad: pinturas, adhesivos, selladores, cemento.
 * <ul>
 *   <li>Si ya caducó, no puede venderse y su cantidad disponible es 0.</li>
 *   <li>Si está por caducar (≤ 30 días), se vende con 20 % de descuento, sin bajar del costo.</li>
 *   <li>Su stock máximo es menor que el de un no perecedero para reducir pérdidas.</li>
 * </ul>
 */
public class ProductoPerecedero extends Producto implements Caducable {

    /** Días de demanda que se cubren por encima del punto de reorden (menos que un no perecedero). */
    public static final int DIAS_COBERTURA = 15;
    /** Descuento aplicado a productos por caducar. */
    public static final double DESCUENTO_POR_CADUCAR = 0.20;

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate fechaCaducidad;

    public ProductoPerecedero(String codigo, String nombre, String categoria, String unidadMedida,
                              int cantidad, int stockMinimo, double costoUnitario, double precioVenta,
                              double espacioUnitarioDm3, double demandaDiaria, Proveedor proveedor,
                              LocalDate fechaCaducidad) {
        super(codigo, nombre, categoria, unidadMedida, cantidad, stockMinimo, costoUnitario,
                precioVenta, espacioUnitarioDm3, demandaDiaria, proveedor);
        setFechaCaducidad(fechaCaducidad);
    }

    // ---------- Implementación de Caducable ----------

    @Override
    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }

    @Override
    public long diasParaCaducar(LocalDate hoy) {
        return ChronoUnit.DAYS.between(hoy, fechaCaducidad);
    }

    @Override
    public boolean estaCaducado(LocalDate hoy) {
        return diasParaCaducar(hoy) < 0;
    }

    @Override
    public boolean estaPorCaducar(LocalDate hoy) {
        long dias = diasParaCaducar(hoy);
        return dias >= 0 && dias <= DIAS_ALERTA;
    }

    // ---------- Polimorfismo: comportamiento propio ----------

    @Override
    public String getTipo() {
        return "Perecedero";
    }

    /** Un producto caducado no se puede usar: su cantidad disponible es 0. */
    @Override
    public int getCantidadDisponible(LocalDate hoy) {
        return estaCaducado(hoy) ? 0 : getCantidad();
    }

    /** Stock máximo = punto de reorden + ⌈demanda diaria × 15 días⌉. */
    @Override
    public int calcularStockMaximo() {
        return calcularPuntoReorden() + (int) Math.ceil(getDemandaDiaria() * DIAS_COBERTURA);
    }

    /** Precio con 20 % de descuento si está por caducar, nunca por debajo del costo. */
    @Override
    public double calcularPrecioVentaFinal(LocalDate hoy) {
        if (estaPorCaducar(hoy)) {
            return Math.max(getPrecioVenta() * (1 - DESCUENTO_POR_CADUCAR), getCostoUnitario());
        }
        return getPrecioVenta();
    }

    @Override
    public boolean puedeVenderse(LocalDate hoy) {
        return getCantidad() > 0 && !estaCaducado(hoy);
    }

    public void setFechaCaducidad(LocalDate fechaCaducidad) {
        if (fechaCaducidad == null) {
            throw new IllegalArgumentException("La fecha de caducidad es obligatoria para un producto perecedero.");
        }
        this.fechaCaducidad = fechaCaducidad;
    }

    @Override
    public String toString() {
        return super.toString() + " | caduca " + fechaCaducidad.format(FORMATO);
    }
}
