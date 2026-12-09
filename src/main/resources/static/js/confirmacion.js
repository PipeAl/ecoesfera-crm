
const CLAVE_COMPRA_CONFIRMADA = "ecoesfera_compra_confirmada";

const numeroVenta = document.getElementById("numeroVenta");
const totalCompra = document.getElementById("totalCompra");
const detalleProductos = document.getElementById("detalleProductos");

// FORMATO DE PRECIOS
function formatoPrecio(valor) {
    return new Intl.NumberFormat("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    }).format(Number(valor) || 0);
}

// RECUPERAR INFORMACIÓN DE LA COMPRA
function mostrarConfirmacion() {
    const compraGuardada = localStorage.getItem(
        CLAVE_COMPRA_CONFIRMADA
    );

    if (!compraGuardada) {
        numeroVenta.textContent = "No disponible";
        totalCompra.textContent = formatoPrecio(0);
        detalleProductos.textContent =
            "No se encontró información de la compra.";
        return;
    }

    try {
        const compra = JSON.parse(compraGuardada);

        numeroVenta.textContent =
            compra.idVenta ?? "No disponible";

        totalCompra.textContent =
            formatoPrecio(compra.total);

        detalleProductos.replaceChildren();

        if (!Array.isArray(compra.productos) ||
            compra.productos.length === 0) {

            detalleProductos.textContent =
                "No hay productos para mostrar.";

            return;
        }

        compra.productos.forEach(producto => {

            const fila = document.createElement("div");
    fila.className = "producto-confirmado";

    const nombre = document.createElement("strong");
    nombre.className = "nombre-producto";
    nombre.textContent = producto.nombre;

    const cantidad = document.createElement("div");
    cantidad.className = "dato-producto";
    cantidad.innerHTML = `
    <span>Cantidad:</span>
    <strong>${producto.cantidad} unidad(es)</strong>`;

    const precio = document.createElement("div");
    precio.className = "dato-producto";
    precio.innerHTML = `
    <span>Valor:</span>
    <strong>${formatoPrecio(producto.subtotal)}</strong>`;

    fila.append(nombre, cantidad, precio);

    detalleProductos.appendChild(fila);
        });

    } catch (error) {
        console.error("Error al mostrar la compra:", error);
        detalleProductos.textContent =
            "No fue posible cargar el resumen de la compra.";
    }
}

mostrarConfirmacion();
