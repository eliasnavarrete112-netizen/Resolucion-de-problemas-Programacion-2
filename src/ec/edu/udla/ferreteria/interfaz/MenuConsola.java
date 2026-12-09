package ec.edu.udla.ferreteria.interfaz;

import ec.edu.udla.ferreteria.modelo.ItemCompra;
import ec.edu.udla.ferreteria.modelo.Movimiento;
import ec.edu.udla.ferreteria.modelo.Producto;
import ec.edu.udla.ferreteria.modelo.ProductoNoPerecedero;
import ec.edu.udla.ferreteria.modelo.ProductoPerecedero;
import ec.edu.udla.ferreteria.modelo.Proveedor;
import ec.edu.udla.ferreteria.negocio.Inventario;
import ec.edu.udla.ferreteria.negocio.InventarioException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Interfaz de usuario por consola. Solo lee datos, valida el formato de la entrada
 * y muestra resultados; las reglas del negocio están en {@link Inventario}.
 */
public class MenuConsola {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String LINEA = "-".repeat(96);

    private final Inventario inventario;
    private final Scanner scanner;

    public MenuConsola(Inventario inventario) {
        this.inventario = inventario;
        this.scanner = new Scanner(System.in);
    }

    /** Muestra el menú principal hasta que el usuario elija salir. */
    public void iniciar() {
        System.out.println("==============================================================");
        System.out.println("   SISTEMA DE INVENTARIO – " + inventario.getNombreEmpresa().toUpperCase());
        System.out.println("==============================================================");
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            String opcion = leerLinea("Seleccione una opción: ");
            System.out.println();
            switch (opcion) {
                case "1": registrarProducto(); break;
                case "2": registrarEntrada(); break;
                case "3": registrarSalida(); break;
                case "4": buscarProducto(); break;
                case "5": listarInventario(); break;
                case "6": mostrarReposicion(); break;
                case "7": mostrarAlertasCaducidad(); break;
                case "8": mostrarOrdenCompra(); break;
                case "9": mostrarHistorial(); break;
                case "0":
                    continuar = false;
                    System.out.println("Hasta pronto.");
                    break;
                default:
                    System.out.println("[ERROR] Opción no válida. Ingrese un número del 0 al 9.");
            }
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("------------------------- MENÚ PRINCIPAL ----------------------");
        System.out.println(" 1. Registrar nuevo producto        6. Productos para reponer");
        System.out.println(" 2. Registrar entrada (compra)      7. Alertas de caducidad");
        System.out.println(" 3. Registrar salida (venta)        8. Orden de compra sugerida");
        System.out.println(" 4. Buscar producto                 9. Historial de movimientos");
        System.out.println(" 5. Listar inventario               0. Salir");
        System.out.printf(" Presupuesto disponible: $%.2f | Espacio libre en bodega: %.1f dm³%n",
                inventario.getPresupuestoDisponible(), inventario.calcularEspacioLibre());
        System.out.println("---------------------------------------------------------------");
    }

    // ===================== RF1 =====================

    private void registrarProducto() {
        System.out.println("== REGISTRAR NUEVO PRODUCTO ==");
        try {
            String tipo = leerTextoObligatorio("Tipo (1 = Perecedero, 2 = No perecedero)");
            if (!tipo.equals("1") && !tipo.equals("2")) {
                throw new IllegalArgumentException("El tipo debe ser 1 o 2.");
            }
            String codigo = leerTextoObligatorio("Código (formato AAA-000)");
            String nombre = leerTextoObligatorio("Nombre");
            String categoria = leerTextoObligatorio("Categoría");
            String unidad = leerTextoObligatorio("Unidad de medida");
            int cantidad = leerEnteroObligatorio("Cantidad");
            int stockMinimo = leerEnteroObligatorio("Stock mínimo");
            double costo = leerDecimalObligatorio("Costo unitario (USD)");
            double precio = leerDecimalObligatorio("Precio de venta (USD)");
            double espacio = leerDecimalObligatorio("Espacio por unidad (dm³)");
            double demanda = leerDecimalObligatorio("Demanda diaria promedio");
            Proveedor proveedor = seleccionarProveedor();

            Producto producto;
            if (tipo.equals("1")) {
                LocalDate fecha = leerFechaObligatoria("Fecha de caducidad (dd/mm/aaaa)");
                producto = new ProductoPerecedero(codigo, nombre, categoria, unidad, cantidad, stockMinimo,
                        costo, precio, espacio, demanda, proveedor, fecha);
            } else {
                int garantia = leerEnteroObligatorio("Garantía en meses (0 si no tiene)");
                producto = new ProductoNoPerecedero(codigo, nombre, categoria, unidad, cantidad, stockMinimo,
                        costo, precio, espacio, demanda, proveedor, garantia);
            }
            inventario.registrarProducto(producto);
            System.out.println("[OK] Producto registrado correctamente:");
            System.out.println("     " + producto);
            System.out.printf("     Costo de la compra inicial: $%.2f | Punto de reorden: %d %s%n",
                    producto.calcularValorInventario(), producto.calcularPuntoReorden(), producto.getUnidadMedida());
        } catch (IllegalArgumentException | InventarioException e) {
            System.out.println("[ERROR] " + e.getMessage());
            System.out.println("        El producto NO fue registrado.");
        }
    }

    private Proveedor seleccionarProveedor() {
        ArrayList<Proveedor> lista = inventario.getProveedores();
        System.out.println("Proveedores disponibles:");
        for (int i = 0; i < lista.size(); i++) {
            System.out.println("   " + (i + 1) + ". " + lista.get(i));
        }
        int opcion = leerEnteroObligatorio("Proveedor (número)");
        if (opcion < 1 || opcion > lista.size()) {
            throw new IllegalArgumentException("El proveedor debe ser un número entre 1 y " + lista.size() + ".");
        }
        return lista.get(opcion - 1);
    }

    // ===================== RF2 =====================

    private void registrarEntrada() {
        System.out.println("== REGISTRAR ENTRADA DE MERCADERÍA ==");
        try {
            String codigo = leerTextoObligatorio("Código del producto");
            int cantidad = leerEnteroObligatorio("Cantidad recibida");
            double costo = inventario.registrarEntrada(codigo, cantidad);
            Producto p = inventario.buscarProducto(codigo);
            System.out.printf("[OK] Entrada registrada: +%d %s de %s. Costo: $%.2f%n",
                    cantidad, p.getUnidadMedida(), p.getNombre(), costo);
            System.out.printf("     Nuevo stock: %d | Presupuesto disponible: $%.2f | Espacio libre: %.1f dm³%n",
                    p.getCantidad(), inventario.getPresupuestoDisponible(), inventario.calcularEspacioLibre());
        } catch (IllegalArgumentException | InventarioException e) {
            System.out.println("[ERROR] " + e.getMessage());
            System.out.println("        La entrada NO fue registrada.");
        }
    }

    // ===================== RF3 =====================

    private void registrarSalida() {
        System.out.println("== REGISTRAR SALIDA (VENTA) ==");
        try {
            String codigo = leerTextoObligatorio("Código del producto");
            int cantidad = leerEnteroObligatorio("Cantidad vendida");
            Producto p = inventario.buscarProducto(codigo);
            double precioFinal = (p == null) ? 0 : p.calcularPrecioVentaFinal(inventario.getFechaActual());
            double total = inventario.registrarSalida(codigo, cantidad);
            System.out.printf("[OK] Venta registrada: %d %s de %s%n", cantidad, p.getUnidadMedida(), p.getNombre());
            if (precioFinal < p.getPrecioVenta()) {
                System.out.printf("     Precio normal $%.2f -> precio con descuento por caducar $%.2f%n",
                        p.getPrecioVenta(), precioFinal);
            } else {
                System.out.printf("     Precio unitario: $%.2f%n", precioFinal);
            }
            System.out.printf("     Total cobrado: $%.2f | Stock restante: %d%n", total, p.getCantidad());
        } catch (IllegalArgumentException | InventarioException e) {
            System.out.println("[ERROR] " + e.getMessage());
            System.out.println("        La venta NO fue registrada.");
        }
    }

    // ===================== RF4 =====================

    private void buscarProducto() {
        System.out.println("== BUSCAR PRODUCTO ==");
        String codigo = leerLinea("Código del producto: ");
        Producto p = inventario.buscarProducto(codigo);
        if (p == null) {
            System.out.println("[AVISO] No existe un producto con el código \"" + codigo + "\".");
            return;
        }
        LocalDate hoy = inventario.getFechaActual();
        System.out.println(LINEA);
        System.out.println(" Código ........... " + p.getCodigo());
        System.out.println(" Nombre ........... " + p.getNombre());
        System.out.println(" Tipo ............. " + p.getTipo() + " | Categoría: " + p.getCategoria());
        System.out.println(" Existencias ...... " + p.getCantidad() + " " + p.getUnidadMedida()
                + " (disponibles: " + p.getCantidadDisponible(hoy) + ")");
        System.out.printf(" Costo / Precio ... $%.2f / $%.2f (precio hoy: $%.2f)%n",
                p.getCostoUnitario(), p.getPrecioVenta(), p.calcularPrecioVentaFinal(hoy));
        System.out.println(" Stock mínimo ..... " + p.getStockMinimo() + " | Punto de reorden: "
                + p.calcularPuntoReorden() + " | Stock máximo: " + p.calcularStockMaximo());
        System.out.println(" Proveedor ........ " + p.getProveedor());
        if (p instanceof ProductoPerecedero) {
            ProductoPerecedero pp = (ProductoPerecedero) p;
            System.out.println(" Caducidad ........ " + pp.getFechaCaducidad().format(FORMATO_FECHA)
                    + " (" + pp.diasParaCaducar(hoy) + " días)");
        } else {
            System.out.println(" Garantía ......... " + ((ProductoNoPerecedero) p).getGarantiaMeses() + " meses");
        }
        System.out.println(" Estado ........... " + estado(p, hoy));
        System.out.println(LINEA);
    }

    // ===================== RF5 =====================

    private void listarInventario() {
        System.out.println("== INVENTARIO – " + inventario.getNombreEmpresa() + " ==");
        LocalDate hoy = inventario.getFechaActual();
        System.out.println(LINEA);
        System.out.printf("%-8s %-32s %-14s %7s %9s %10s  %s%n",
                "Código", "Nombre", "Tipo", "Stock", "Costo", "Valor", "Estado");
        System.out.println(LINEA);
        for (Producto p : inventario.getProductos()) {
            System.out.printf("%-8s %-32s %-14s %7d %9.2f %10.2f  %s%n",
                    p.getCodigo(), recortar(p.getNombre(), 32), p.getTipo(), p.getCantidad(),
                    p.getCostoUnitario(), p.calcularValorInventario(), estado(p, hoy));
        }
        System.out.println(LINEA);
        System.out.printf("Productos: %d | Valor total del inventario: $%.2f%n",
                inventario.getProductos().size(), inventario.calcularValorTotal());
        System.out.printf("Bodega: %.1f de %.1f dm³ ocupados (%.1f %%)%n",
                inventario.calcularEspacioOcupado(), inventario.getCapacidadBodegaDm3(),
                100 * inventario.calcularEspacioOcupado() / inventario.getCapacidadBodegaDm3());
        System.out.printf("Presupuesto del mes: $%.2f | Gastado: $%.2f | Disponible: $%.2f%n",
                inventario.getPresupuestoMensual(), inventario.getGastoDelMes(), inventario.getPresupuestoDisponible());
    }

    // ===================== RF6 =====================

    private void mostrarReposicion() {
        System.out.println("== PRODUCTOS PARA REPONER (stock disponible <= punto de reorden) ==");
        ArrayList<Producto> lista = inventario.obtenerProductosParaReponer();
        if (lista.isEmpty()) {
            System.out.println("[OK] Ningún producto necesita reposición.");
            return;
        }
        LocalDate hoy = inventario.getFechaActual();
        System.out.println(LINEA);
        System.out.printf("%-8s %-32s %10s %8s %8s %8s  %s%n",
                "Código", "Nombre", "Disponible", "Mínimo", "Reorden", "Sugerido", "Nivel");
        System.out.println(LINEA);
        for (Producto p : lista) {
            System.out.printf("%-8s %-32s %10d %8d %8d %8d  %s%n",
                    p.getCodigo(), recortar(p.getNombre(), 32), p.getCantidadDisponible(hoy), p.getStockMinimo(),
                    p.calcularPuntoReorden(), p.calcularCantidadSugerida(hoy),
                    p.estaEnNivelCritico(hoy) ? "CRÍTICO" : "Reordenar");
        }
        System.out.println(LINEA);
        System.out.println("Punto de reorden = ⌈demanda diaria × días de entrega del proveedor⌉ + stock mínimo");
    }

    // ===================== RF7 =====================

    private void mostrarAlertasCaducidad() {
        System.out.println("== ALERTAS DE CADUCIDAD (caducados o a " + ProductoPerecedero.DIAS_ALERTA + " días o menos) ==");
        ArrayList<ProductoPerecedero> lista = inventario.obtenerPerecederosEnRiesgo();
        if (lista.isEmpty()) {
            System.out.println("[OK] No hay productos caducados ni por caducar.");
            return;
        }
        LocalDate hoy = inventario.getFechaActual();
        System.out.println(LINEA);
        System.out.printf("%-8s %-32s %6s %12s %6s %9s %9s  %s%n",
                "Código", "Nombre", "Stock", "Caduca", "Días", "Precio", "Precio hoy", "Acción");
        System.out.println(LINEA);
        for (ProductoPerecedero p : lista) {
            String accion = p.estaCaducado(hoy) ? "CADUCADO: dar de baja" : "Vender con 20 % desc.";
            System.out.printf("%-8s %-32s %6d %12s %6d %9.2f %9.2f  %s%n",
                    p.getCodigo(), recortar(p.getNombre(), 32), p.getCantidad(),
                    p.getFechaCaducidad().format(FORMATO_FECHA), p.diasParaCaducar(hoy),
                    p.getPrecioVenta(), p.calcularPrecioVentaFinal(hoy), accion);
        }
        System.out.println(LINEA);
    }

    // ===================== RF8 =====================

    private void mostrarOrdenCompra() {
        System.out.println("== ORDEN DE COMPRA SUGERIDA ==");
        System.out.printf("Presupuesto disponible: $%.2f | Espacio libre: %.1f dm³%n",
                inventario.getPresupuestoDisponible(), inventario.calcularEspacioLibre());
        ArrayList<ItemCompra> orden = inventario.generarOrdenCompra();
        if (orden.isEmpty()) {
            System.out.println("[AVISO] No se sugiere ninguna compra (no hace falta reponer o no hay presupuesto).");
            return;
        }
        double total = 0;
        double espacio = 0;
        System.out.println(LINEA);
        for (ItemCompra item : orden) {
            System.out.println(" " + item + "   (" + item.getProducto().getProveedor().getNombre() + ")");
            total += item.calcularSubtotal();
            espacio += item.calcularEspacio();
        }
        System.out.println(LINEA);
        System.out.printf(" TOTAL: $%.2f de $%.2f disponibles | Espacio requerido: %.1f dm³%n",
                total, inventario.getPresupuestoDisponible(), espacio);
        System.out.println(" Criterio: primero se cubre el punto de reorden de los más urgentes; con el saldo");
        System.out.println(" se completa hasta el stock máximo. La orden NO se ejecuta: es una sugerencia.");
    }

    // ===================== RF9 =====================

    private void mostrarHistorial() {
        System.out.println("== HISTORIAL DE MOVIMIENTOS ==");
        ArrayList<Movimiento> lista = inventario.getMovimientos();
        if (lista.isEmpty()) {
            System.out.println("[AVISO] Todavía no hay movimientos registrados en esta sesión.");
            return;
        }
        System.out.println(LINEA);
        for (Movimiento m : lista) {
            System.out.println(" " + m);
        }
        System.out.println(LINEA);
        System.out.println(" Movimientos: " + lista.size());
    }

    // ===================== Lectura y validación de la entrada =====================

    private String leerLinea(String mensaje) {
        System.out.print(mensaje);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
    }

    /** Lee un texto que no puede quedar vacío. */
    private String leerTextoObligatorio(String campo) {
        String valor = leerLinea(campo + ": ");
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" es obligatorio.");
        }
        return valor;
    }

    private int leerEnteroObligatorio(String campo) {
        String valor = leerLinea(campo + ": ");
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + campo + "\" debe ser un número entero (se ingresó \"" + valor + "\").");
        }
    }

    private double leerDecimalObligatorio(String campo) {
        String valor = leerLinea(campo + ": ");
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            return Double.parseDouble(valor.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + campo + "\" debe ser un número (se ingresó \"" + valor + "\").");
        }
    }

    private LocalDate leerFechaObligatoria(String campo) {
        String valor = leerLinea(campo + ": ");
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            return LocalDate.parse(valor, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha debe tener el formato dd/mm/aaaa (se ingresó \"" + valor + "\").");
        }
    }

    // ===================== Auxiliares de presentación =====================

    private String estado(Producto p, LocalDate hoy) {
        if (p instanceof ProductoPerecedero) {
            ProductoPerecedero pp = (ProductoPerecedero) p;
            if (pp.estaCaducado(hoy)) {
                return "CADUCADO";
            }
            if (pp.estaPorCaducar(hoy)) {
                return "Por caducar (" + pp.diasParaCaducar(hoy) + " d)";
            }
        }
        if (p.estaEnNivelCritico(hoy)) {
            return "Stock CRÍTICO";
        }
        if (p.necesitaReposicion(hoy)) {
            return "Reponer";
        }
        return "OK";
    }

    private String recortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
