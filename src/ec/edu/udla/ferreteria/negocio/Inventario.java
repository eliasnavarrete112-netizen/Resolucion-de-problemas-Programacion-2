package ec.edu.udla.ferreteria.negocio;

import ec.edu.udla.ferreteria.modelo.Caducable;
import ec.edu.udla.ferreteria.modelo.ItemCompra;
import ec.edu.udla.ferreteria.modelo.Movimiento;
import ec.edu.udla.ferreteria.modelo.Producto;
import ec.edu.udla.ferreteria.modelo.ProductoPerecedero;
import ec.edu.udla.ferreteria.modelo.Proveedor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Lógica de negocio del inventario de la ferretería.
 * <p>
 * Aplica las restricciones del sistema:
 * <ul>
 *   <li>Presupuesto mensual de compras: ninguna compra puede superar el saldo disponible.</li>
 *   <li>Capacidad de la bodega (dm³): ningún ingreso puede superar el espacio libre.</li>
 *   <li>Caducidad: no se registran ni se venden productos caducados.</li>
 *   <li>Tiempos de entrega: el punto de reorden considera los días que tarda cada proveedor.</li>
 * </ul>
 */
public class Inventario {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String nombreEmpresa;
    private double presupuestoMensual;
    private double gastoDelMes;
    private double capacidadBodegaDm3;
    private final ArrayList<Producto> productos;
    private final ArrayList<Proveedor> proveedores;
    private final ArrayList<Movimiento> movimientos;

    /**
     * @param nombreEmpresa      nombre de la ferretería
     * @param presupuestoMensual presupuesto de compras del mes en USD
     * @param capacidadBodegaDm3 capacidad útil de la bodega en dm³
     */
    public Inventario(String nombreEmpresa, double presupuestoMensual, double capacidadBodegaDm3) {
        if (nombreEmpresa == null || nombreEmpresa.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio.");
        }
        if (presupuestoMensual <= 0 || capacidadBodegaDm3 <= 0) {
            throw new IllegalArgumentException("El presupuesto y la capacidad de bodega deben ser mayores que 0.");
        }
        this.nombreEmpresa = nombreEmpresa.trim();
        this.presupuestoMensual = presupuestoMensual;
        this.capacidadBodegaDm3 = capacidadBodegaDm3;
        this.gastoDelMes = 0;
        this.productos = new ArrayList<>();
        this.proveedores = new ArrayList<>();
        this.movimientos = new ArrayList<>();
    }

    /** @return la fecha del sistema; se usa para caducidad y descuentos */
    public LocalDate getFechaActual() {
        return LocalDate.now();
    }

    // ===================== Proveedores =====================

    public void registrarProveedor(Proveedor proveedor) throws InventarioException {
        if (proveedor == null) {
            throw new InventarioException("No se puede registrar un proveedor vacío.");
        }
        if (buscarProveedor(proveedor.getRuc()) != null) {
            throw new InventarioException("Ya existe un proveedor con el RUC " + proveedor.getRuc() + ".");
        }
        proveedores.add(proveedor);
    }

    public Proveedor buscarProveedor(String ruc) {
        for (Proveedor p : proveedores) {
            if (p.getRuc().equals(ruc.trim())) {
                return p;
            }
        }
        return null;
    }

    // ===================== RF1: registrar producto =====================

    /**
     * Registra un producto nuevo comprado para la ferretería.
     * Valida código único, caducidad, espacio en bodega y presupuesto de la compra inicial.
     */
    public void registrarProducto(Producto producto) throws InventarioException {
        verificarCodigoUnico(producto);
        LocalDate hoy = getFechaActual();
        if (producto instanceof Caducable && ((Caducable) producto).estaCaducado(hoy)) {
            throw new InventarioException("No se puede registrar " + producto.getCodigo()
                    + ": su fecha de caducidad ya pasó.");
        }
        verificarEspacio(producto.calcularEspacioOcupado());
        double costoCompra = producto.calcularValorInventario();
        verificarPresupuesto(costoCompra);

        productos.add(producto);
        gastoDelMes += costoCompra;
        movimientos.add(new Movimiento(Movimiento.REGISTRO, producto, producto.getCantidad(), costoCompra));
    }

    /**
     * Carga existencias que ya están físicamente en la bodega (migración del inventario en papel).
     * No consume presupuesto ni valida caducidad, porque no es una compra nueva.
     */
    public void cargarExistenciaInicial(Producto producto) throws InventarioException {
        verificarCodigoUnico(producto);
        productos.add(producto);
    }

    // ===================== RF2: entrada de mercadería =====================

    /**
     * Registra la llegada de un pedido.
     *
     * @return costo de la compra
     */
    public double registrarEntrada(String codigo, int cantidad) throws InventarioException {
        Producto producto = obtenerProducto(codigo);
        if (cantidad <= 0) {
            throw new InventarioException("La cantidad a ingresar debe ser mayor que 0.");
        }
        double costo = cantidad * producto.getCostoUnitario();
        verificarPresupuesto(costo);
        verificarEspacio(cantidad * producto.getEspacioUnitarioDm3());

        producto.aumentarStock(cantidad);
        gastoDelMes += costo;
        movimientos.add(new Movimiento(Movimiento.ENTRADA, producto, cantidad, costo));
        return costo;
    }

    // ===================== RF3: salida (venta) =====================

    /**
     * Registra una venta aplicando el precio final del producto (polimorfismo).
     *
     * @return total cobrado
     */
    public double registrarSalida(String codigo, int cantidad) throws InventarioException {
        Producto producto = obtenerProducto(codigo);
        LocalDate hoy = getFechaActual();
        if (cantidad <= 0) {
            throw new InventarioException("La cantidad a vender debe ser mayor que 0.");
        }
        if (producto instanceof Caducable && ((Caducable) producto).estaCaducado(hoy)) {
            throw new InventarioException("Venta bloqueada: " + producto.getCodigo() + " está CADUCADO desde el "
                    + ((Caducable) producto).getFechaCaducidad().format(FORMATO_FECHA) + ". Debe darse de baja.");
        }
        if (!producto.puedeVenderse(hoy)) {
            throw new InventarioException(producto.getCodigo() + " no tiene existencias para vender.");
        }
        if (cantidad > producto.getCantidad()) {
            throw new InventarioException("Stock insuficiente de " + producto.getCodigo() + ": se pidieron "
                    + cantidad + " y solo hay " + producto.getCantidad() + " " + producto.getUnidadMedida() + ".");
        }
        double total = cantidad * producto.calcularPrecioVentaFinal(hoy);
        producto.disminuirStock(cantidad);
        movimientos.add(new Movimiento(Movimiento.SALIDA, producto, cantidad, total));
        return total;
    }

    // ===================== RF4 / RF5: consulta =====================

    /** @return el producto o null si no existe */
    public Producto buscarProducto(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<Producto> getProductos() {
        return new ArrayList<>(productos);
    }

    public double calcularValorTotal() {
        double total = 0;
        for (Producto p : productos) {
            total += p.calcularValorInventario();
        }
        return total;
    }

    public double calcularEspacioOcupado() {
        double total = 0;
        for (Producto p : productos) {
            total += p.calcularEspacioOcupado();
        }
        return total;
    }

    public double calcularEspacioLibre() {
        return capacidadBodegaDm3 - calcularEspacioOcupado();
    }

    public double getPresupuestoDisponible() {
        return presupuestoMensual - gastoDelMes;
    }

    // ===================== RF6: reposición =====================

    /** @return productos cuya cantidad disponible está en o bajo el punto de reorden */
    public ArrayList<Producto> obtenerProductosParaReponer() {
        LocalDate hoy = getFechaActual();
        ArrayList<Producto> lista = new ArrayList<>();
        for (Producto p : productos) {
            if (p.necesitaReposicion(hoy)) {
                lista.add(p);
            }
        }
        ordenarPorCobertura(lista, hoy);
        return lista;
    }

    // ===================== RF7: alertas de caducidad =====================

    /** @return perecederos caducados o por caducar, del más urgente al menos urgente */
    public ArrayList<ProductoPerecedero> obtenerPerecederosEnRiesgo() {
        LocalDate hoy = getFechaActual();
        ArrayList<ProductoPerecedero> lista = new ArrayList<>();
        for (Producto p : productos) {
            if (p instanceof ProductoPerecedero) {
                ProductoPerecedero pp = (ProductoPerecedero) p;
                if (pp.estaCaducado(hoy) || pp.estaPorCaducar(hoy)) {
                    lista.add(pp);
                }
            }
        }
        lista.sort((a, b) -> Long.compare(a.diasParaCaducar(hoy), b.diasParaCaducar(hoy)));
        return lista;
    }

    // ===================== RF8: orden de compra sugerida =====================

    /**
     * Genera una orden de compra que respeta el presupuesto disponible y el espacio libre.
     * <p>
     * Algoritmo voraz en dos pasadas, ordenado por cobertura (disponible / punto de reorden):
     * <ol>
     *   <li>Primero se lleva cada producto hasta su punto de reorden (evita quiebres de stock).</li>
     *   <li>Con lo que sobra se completa hasta el stock máximo.</li>
     * </ol>
     * No ejecuta la compra: solo la sugiere.
     */
    public ArrayList<ItemCompra> generarOrdenCompra() {
        LocalDate hoy = getFechaActual();
        ArrayList<Producto> candidatos = obtenerProductosParaReponer();
        int[] asignado = new int[candidatos.size()];
        double saldo = getPresupuestoDisponible();
        double espacio = calcularEspacioLibre();

        for (int pasada = 1; pasada <= 2; pasada++) {
            for (int i = 0; i < candidatos.size(); i++) {
                Producto p = candidatos.get(i);
                int objetivo = (pasada == 1) ? p.calcularPuntoReorden() : p.calcularStockMaximo();
                int faltan = objetivo - p.getCantidadDisponible(hoy) - asignado[i];
                if (faltan <= 0) {
                    continue;
                }
                int porPresupuesto = (int) Math.floor(saldo / p.getCostoUnitario());
                int porEspacio = (int) Math.floor(espacio / p.getEspacioUnitarioDm3());
                int unidades = Math.min(faltan, Math.min(porPresupuesto, porEspacio));
                if (unidades > 0) {
                    asignado[i] += unidades;
                    saldo -= unidades * p.getCostoUnitario();
                    espacio -= unidades * p.getEspacioUnitarioDm3();
                }
            }
        }

        ArrayList<ItemCompra> orden = new ArrayList<>();
        for (int i = 0; i < candidatos.size(); i++) {
            if (asignado[i] > 0) {
                orden.add(new ItemCompra(candidatos.get(i), asignado[i]));
            }
        }
        return orden;
    }

    // ===================== RF9: historial =====================

    public ArrayList<Movimiento> getMovimientos() {
        return new ArrayList<>(movimientos);
    }

    // ===================== Validaciones internas =====================

    private Producto obtenerProducto(String codigo) throws InventarioException {
        Producto producto = buscarProducto(codigo);
        if (producto == null) {
            throw new InventarioException("No existe un producto con el código " + codigo + ".");
        }
        return producto;
    }

    private void verificarCodigoUnico(Producto producto) throws InventarioException {
        if (producto == null) {
            throw new InventarioException("No se puede registrar un producto vacío.");
        }
        if (buscarProducto(producto.getCodigo()) != null) {
            throw new InventarioException("Ya existe un producto con el código " + producto.getCodigo() + ".");
        }
    }

    private void verificarPresupuesto(double costo) throws InventarioException {
        if (costo > getPresupuestoDisponible() + 1e-9) {
            throw new InventarioException(String.format(
                    "La compra cuesta $%.2f y el presupuesto disponible del mes es $%.2f.",
                    costo, getPresupuestoDisponible()));
        }
    }

    private void verificarEspacio(double espacioRequerido) throws InventarioException {
        if (espacioRequerido > calcularEspacioLibre() + 1e-9) {
            throw new InventarioException(String.format(
                    "No hay espacio en bodega: se necesitan %.1f dm³ y solo quedan %.1f dm³ libres.",
                    espacioRequerido, calcularEspacioLibre()));
        }
    }

    /** Ordena de menor a mayor cobertura: los más urgentes primero. */
    private void ordenarPorCobertura(ArrayList<Producto> lista, LocalDate hoy) {
        lista.sort((a, b) -> Double.compare(
                (double) a.getCantidadDisponible(hoy) / Math.max(1, a.calcularPuntoReorden()),
                (double) b.getCantidadDisponible(hoy) / Math.max(1, b.calcularPuntoReorden())));
    }

    // ===================== Getters y setters =====================

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public double getPresupuestoMensual() {
        return presupuestoMensual;
    }

    public void setPresupuestoMensual(double presupuestoMensual) {
        if (presupuestoMensual <= 0) {
            throw new IllegalArgumentException("El presupuesto mensual debe ser mayor que 0.");
        }
        this.presupuestoMensual = presupuestoMensual;
    }

    public double getGastoDelMes() {
        return gastoDelMes;
    }

    /** Permite cargar lo ya gastado en el mes cuando se empieza a usar el sistema. */
    public void setGastoDelMes(double gastoDelMes) {
        if (gastoDelMes < 0 || gastoDelMes > presupuestoMensual) {
            throw new IllegalArgumentException("El gasto del mes debe estar entre 0 y el presupuesto mensual.");
        }
        this.gastoDelMes = gastoDelMes;
    }

    public double getCapacidadBodegaDm3() {
        return capacidadBodegaDm3;
    }

    public ArrayList<Proveedor> getProveedores() {
        return new ArrayList<>(proveedores);
    }
}
