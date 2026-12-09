package ec.edu.udla.ferreteria.interfaz;

import ec.edu.udla.ferreteria.negocio.DatosIniciales;
import ec.edu.udla.ferreteria.negocio.Inventario;

/**
 * Punto de entrada del Sistema de Inventario de la Ferretería El Constructor.
 */
public class Main {

    public static void main(String[] args) {
        Inventario inventario = DatosIniciales.crear();
        new MenuConsola(inventario).iniciar();
    }
}
