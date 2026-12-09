package ec.edu.udla.ferreteria.modelo;

import java.time.LocalDate;

/**
 * Superclase abstracta de todos los productos de la ferretería.
 * <p>
 * Concentra los datos comunes (encapsulados y validados) y define el
 * comportamiento que cada tipo de producto implementa a su manera
 * (polimorfismo): stock máximo, precio final y si puede venderse.
 */
public abstract class Producto {

    private String codigo;
    private String nombre;
    private String categoria;
    private String unidadMedida;
    private int cantidad;
    private int stockMinimo;
    private double costoUnitario;
    private double precioVenta;
    private double espacioUnitarioDm3;
    private double demandaDiaria;
    private Proveedor proveedor;

    /**
     * @param codigo             código con formato AAA-000 (ej. TOR-001)
     * @param nombre             nombre comercial
     * @param categoria          categoría (Fijaciones, Pinturas, Plomería...)
     * @param unidadMedida       unidad, metro, galón, saco...
     * @param cantidad           existencias actuales (≥ 0)
     * @param stockMinimo        stock de seguridad (≥ 0)
     * @param costoUnitario      costo de compra en USD (> 0)
     * @param precioVenta        precio de venta en USD (≥ costo)
     * @param espacioUnitarioDm3 espacio que ocupa una unidad en bodega, en dm³ (> 0)
     * @param demandaDiaria      unidades vendidas por día en promedio (≥ 0)
     * @param proveedor          proveedor que lo abastece
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Producto(String codigo, String nombre, String categoria, String unidadMedida,
                    int cantidad, int stockMinimo, double costoUnitario, double precioVenta,
                    double espacioUnitarioDm3, double demandaDiaria, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setCategoria(categoria);
        setUnidadMedida(unidadMedida);
        setCantidad(cantidad);
        setStockMinimo(stockMinimo);
        setCostoUnitario(costoUnitario);
        setPrecioVenta(precioVenta);
        setEspacioUnitarioDm3(espacioUnitarioDm3);
        setDemandaDiaria(demandaDiaria);
        setProveedor(proveedor);
    }

    // ===================== Métodos abstractos (polimorfismo) =====================

    /** @return "Perecedero" o "No perecedero" */
    public abstract String getTipo();

    /** @return cantidad máxima que conviene tener en bodega */
    public abstract int calcularStockMaximo();

    /** @return precio que se cobra hoy (puede incluir descuentos) */
    public abstract double calcularPrecioVentaFinal(LocalDate hoy);

    /** @return true si el producto puede venderse en la fecha indicada */
    public abstract boolean puedeVenderse(LocalDate hoy);

    // ===================== Lógica común =====================

    /**
     * Unidades realmente utilizables. Las subclases pueden redefinirlo
     * (un perecedero caducado tiene 0 unidades disponibles).
     */
    public int getCantidadDisponible(LocalDate hoy) {
        return cantidad;
    }

    /**
     * Punto de reorden: ROP = ⌈demanda diaria × tiempo de entrega⌉ + stock mínimo.
     * Cuando las existencias bajan a este valor hay que pedir para no quedarse sin stock
     * mientras llega el pedido.
     */
    public int calcularPuntoReorden() {
        return (int) Math.ceil(demandaDiaria * proveedor.getTiempoEntregaDias()) + stockMinimo;
    }

    /** @return true si la cantidad disponible es menor o igual al punto de reorden */
    public boolean necesitaReposicion(LocalDate hoy) {
        return getCantidadDisponible(hoy) <= calcularPuntoReorden();
    }

    /** @return true si la cantidad disponible está por debajo del stock mínimo */
    public boolean estaEnNivelCritico(LocalDate hoy) {
        return getCantidadDisponible(hoy) < stockMinimo;
    }

    /** @return unidades sugeridas para llegar al stock máximo (0 si no necesita reposición) */
    public int calcularCantidadSugerida(LocalDate hoy) {
        if (!necesitaReposicion(hoy)) {
            return 0;
        }
        return Math.max(0, calcularStockMaximo() - getCantidadDisponible(hoy));
    }

    /** @return costo total de las existencias (cantidad × costo unitario) */
    public double calcularValorInventario() {
        return cantidad * costoUnitario;
    }

    /** @return espacio que ocupan las existencias en bodega, en dm³ */
    public double calcularEspacioOcupado() {
        return cantidad * espacioUnitarioDm3;
    }

    /** Suma unidades al stock (ingreso de mercadería). */
    public void aumentarStock(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad a ingresar debe ser mayor que 0.");
        }
        cantidad += unidades;
    }

    /** Resta unidades del stock (venta o baja). */
    public void disminuirStock(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad a retirar debe ser mayor que 0.");
        }
        if (unidades > cantidad) {
            throw new IllegalArgumentException("No hay suficientes existencias de " + codigo + ".");
        }
        cantidad -= unidades;
    }

    // ===================== Getters y setters con validación =====================

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        String c = codigo.trim().toUpperCase();
        if (!c.matches("[A-Z]{3}-\\d{3}")) {
            throw new IllegalArgumentException("El código debe tener el formato AAA-000 (ej. TOR-001).");
        }
        this.codigo = c;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        this.categoria = categoria.trim();
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        if (unidadMedida == null || unidadMedida.trim().isEmpty()) {
            throw new IllegalArgumentException("La unidad de medida es obligatoria.");
        }
        this.unidadMedida = unidadMedida.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa.");
        }
        this.cantidad = cantidad;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
        }
        this.stockMinimo = stockMinimo;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(double costoUnitario) {
        if (costoUnitario <= 0) {
            throw new IllegalArgumentException("El costo unitario debe ser mayor que 0.");
        }
        this.costoUnitario = costoUnitario;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    /** El precio de venta no puede ser menor al costo (la ferretería no vende a pérdida). */
    public void setPrecioVenta(double precioVenta) {
        if (precioVenta <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor que 0.");
        }
        if (precioVenta < costoUnitario) {
            throw new IllegalArgumentException("El precio de venta no puede ser menor que el costo ($"
                    + String.format("%.2f", costoUnitario) + ").");
        }
        this.precioVenta = precioVenta;
    }

    public double getEspacioUnitarioDm3() {
        return espacioUnitarioDm3;
    }

    public void setEspacioUnitarioDm3(double espacioUnitarioDm3) {
        if (espacioUnitarioDm3 <= 0) {
            throw new IllegalArgumentException("El espacio por unidad debe ser mayor que 0.");
        }
        this.espacioUnitarioDm3 = espacioUnitarioDm3;
    }

    public double getDemandaDiaria() {
        return demandaDiaria;
    }

    public void setDemandaDiaria(double demandaDiaria) {
        if (demandaDiaria < 0) {
            throw new IllegalArgumentException("La demanda diaria no puede ser negativa.");
        }
        this.demandaDiaria = demandaDiaria;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El producto debe tener un proveedor.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %d %s | costo $%.2f | precio $%.2f | %s",
                codigo, nombre, categoria, cantidad, unidadMedida, costoUnitario, precioVenta, getTipo());
    }
}
