package ec.edu.udla.ferreteria.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registro de un movimiento de inventario (registro inicial, entrada o salida).
 * Permite la trazabilidad que hoy la ferretería no tiene.
 */
public class Movimiento {

    public static final String REGISTRO = "REGISTRO";
    public static final String ENTRADA = "ENTRADA";
    public static final String SALIDA = "SALIDA";

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String tipo;
    private final LocalDateTime fechaHora;
    private final Producto producto;
    private final int cantidad;
    private final double monto;

    /**
     * @param tipo     REGISTRO, ENTRADA o SALIDA
     * @param producto producto afectado
     * @param cantidad unidades movidas
     * @param monto    costo (registro/entrada) o venta (salida) en USD
     */
    public Movimiento(String tipo, Producto producto, int cantidad, double monto) {
        if (!tipo.equals(REGISTRO) && !tipo.equals(ENTRADA) && !tipo.equals(SALIDA)) {
            throw new IllegalArgumentException("Tipo de movimiento no válido: " + tipo);
        }
        this.tipo = tipo;
        this.fechaHora = LocalDateTime.now();
        this.producto = producto;
        this.cantidad = cantidad;
        this.monto = monto;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getMonto() {
        return monto;
    }

    @Override
    public String toString() {
        return String.format("%s | %-8s | %s %-32s | %4d | $%9.2f",
                fechaHora.format(FORMATO), tipo, producto.getCodigo(), producto.getNombre(), cantidad, monto);
    }
}
