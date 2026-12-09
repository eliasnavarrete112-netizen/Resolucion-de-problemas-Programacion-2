package ec.edu.udla.ferreteria.negocio;

import ec.edu.udla.ferreteria.modelo.ProductoNoPerecedero;
import ec.edu.udla.ferreteria.modelo.ProductoPerecedero;
import ec.edu.udla.ferreteria.modelo.Proveedor;

import java.time.LocalDate;

/**
 * Carga el inventario existente de la Ferretería El Constructor
 * (lo que hoy está anotado en cuadernos y hojas de Excel).
 * Las fechas de caducidad son relativas a la fecha actual para que
 * los casos de prueba se puedan repetir cualquier día.
 */
public final class DatosIniciales {

    public static final double PRESUPUESTO_MENSUAL = 3000.00;
    public static final double GASTO_YA_REALIZADO = 2700.00;
    public static final double CAPACIDAD_BODEGA_DM3 = 2500.0;   // 2,5 m³ útiles

    private DatosIniciales() {
    }

    public static Inventario crear() {
        Inventario inv = new Inventario("Ferretería El Constructor", PRESUPUESTO_MENSUAL, CAPACIDAD_BODEGA_DM3);
        inv.setGastoDelMes(GASTO_YA_REALIZADO);
        LocalDate hoy = LocalDate.now();

        Proveedor andina = new Proveedor("1790012345001", "Distribuidora Ferretera Andina", "02-234-5678", 5);
        Proveedor pacifico = new Proveedor("1791234567001", "Pinturas y Adhesivos del Pacífico", "04-261-3344", 3);
        Proveedor agregados = new Proveedor("1799876543001", "Cementos y Agregados Sierra", "02-287-9900", 2);

        try {
            inv.registrarProveedor(andina);
            inv.registrarProveedor(pacifico);
            inv.registrarProveedor(agregados);

            // ---------- No perecederos ----------
            inv.cargarExistenciaInicial(new ProductoNoPerecedero("TOR-001", "Tornillo autorroscante 1\"", "Fijaciones",
                    "unidad", 1200, 300, 0.03, 0.06, 0.005, 80, andina, 0));
            inv.cargarExistenciaInicial(new ProductoNoPerecedero("MAR-002", "Martillo de uña 16 oz", "Herramientas",
                    "unidad", 25, 8, 6.50, 11.90, 1.2, 1.5, andina, 12));
            inv.cargarExistenciaInicial(new ProductoNoPerecedero("CAB-003", "Cable eléctrico #12", "Eléctricos",
                    "metro", 150, 100, 0.45, 0.80, 0.05, 40, andina, 0));
            inv.cargarExistenciaInicial(new ProductoNoPerecedero("TUB-004", "Tubo PVC 1/2\" x 3 m", "Plomería",
                    "unidad", 12, 20, 2.10, 3.75, 3.0, 6, andina, 0));
            inv.cargarExistenciaInicial(new ProductoNoPerecedero("LLA-005", "Llave de paso 1/2\"", "Plomería",
                    "unidad", 40, 10, 3.20, 5.50, 0.4, 1, andina, 6));

            // ---------- Perecederos ----------
            inv.cargarExistenciaInicial(new ProductoPerecedero("PIN-101", "Pintura látex blanca (galón)", "Pinturas",
                    "galón", 30, 10, 9.80, 15.50, 4.0, 2, pacifico, hoy.plusDays(180)));
            inv.cargarExistenciaInicial(new ProductoPerecedero("PIN-102", "Esmalte negro 1/4 galón", "Pinturas",
                    "unidad", 18, 6, 4.10, 7.25, 1.1, 0.8, pacifico, hoy.plusDays(20)));
            inv.cargarExistenciaInicial(new ProductoPerecedero("SIL-103", "Silicón transparente 280 ml", "Adhesivos",
                    "unidad", 9, 12, 2.30, 4.20, 0.35, 1.5, pacifico, hoy.plusDays(90)));
            inv.cargarExistenciaInicial(new ProductoPerecedero("CEM-104", "Cemento gris 50 kg", "Construcción",
                    "saco", 40, 15, 7.90, 9.50, 35.0, 4, agregados, hoy.plusDays(75)));
            inv.cargarExistenciaInicial(new ProductoPerecedero("PEG-105", "Pegamento de contacto 1/4 galón", "Adhesivos",
                    "unidad", 6, 4, 5.60, 9.80, 1.0, 0.3, pacifico, hoy.minusDays(4)));
        } catch (InventarioException e) {
            throw new IllegalStateException("Error al cargar los datos iniciales: " + e.getMessage(), e);
        }
        return inv;
    }
}
