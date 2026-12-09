package ec.edu.udla.ferreteria.modelo;

import java.time.LocalDate;

/**
 * Contrato para los productos que tienen fecha de caducidad
 * (pinturas, adhesivos, cemento, selladores).
 */
public interface Caducable {

    /** Días antes del vencimiento en los que el producto se considera "por caducar". */
    int DIAS_ALERTA = 30;

    LocalDate getFechaCaducidad();

    /**
     * @param hoy fecha de referencia
     * @return días que faltan para la caducidad (negativo si ya caducó)
     */
    long diasParaCaducar(LocalDate hoy);

    /** @return true si la fecha de caducidad ya pasó */
    boolean estaCaducado(LocalDate hoy);

    /** @return true si no ha caducado pero le quedan {@link #DIAS_ALERTA} días o menos */
    boolean estaPorCaducar(LocalDate hoy);
}
