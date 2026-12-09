package ec.edu.udla.ferreteria.modelo;

import java.time.LocalDate;

/**
 * Producto que no caduca: herramientas, tornillería, tubería, material eléctrico.
 * Se puede tener más stock porque no hay riesgo de pérdida por vencimiento.
 */
public class ProductoNoPerecedero extends Producto {

    /** Días de demanda que se cubren por encima del punto de reorden. */
    public static final int DIAS_COBERTURA = 30;

    private int garantiaMeses;

    public ProductoNoPerecedero(String codigo, String nombre, String categoria, String unidadMedida,
                                int cantidad, int stockMinimo, double costoUnitario, double precioVenta,
                                double espacioUnitarioDm3, double demandaDiaria, Proveedor proveedor,
                                int garantiaMeses) {
        super(codigo, nombre, categoria, unidadMedida, cantidad, stockMinimo, costoUnitario,
                precioVenta, espacioUnitarioDm3, demandaDiaria, proveedor);
        setGarantiaMeses(garantiaMeses);
    }

    @Override
    public String getTipo() {
        return "No perecedero";
    }

    /** Stock máximo = punto de reorden + ⌈demanda diaria × 30 días⌉. */
    @Override
    public int calcularStockMaximo() {
        return calcularPuntoReorden() + (int) Math.ceil(getDemandaDiaria() * DIAS_COBERTURA);
    }

    /** No tiene descuentos por fecha: se vende al precio normal. */
    @Override
    public double calcularPrecioVentaFinal(LocalDate hoy) {
        return getPrecioVenta();
    }

    @Override
    public boolean puedeVenderse(LocalDate hoy) {
        return getCantidad() > 0;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > 120) {
            throw new IllegalArgumentException("La garantía debe estar entre 0 y 120 meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }

    @Override
    public String toString() {
        return super.toString() + (garantiaMeses > 0 ? " | garantía " + garantiaMeses + " meses" : "");
    }
}
