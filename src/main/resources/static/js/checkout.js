
const CLAVE_CARRITO = "ecoesfera_carrito";
const CLAVE_COMPRA_CONFIRMADA = "ecoesfera_compra_confirmada";

// ELEMENTOS DEL HTML
const formulario = document.getElementById("formularioCompra");
const productosResumen = document.getElementById("productosResumen");
const subtotalCompra = document.getElementById("subtotalCompra");
const totalCompra = document.getElementById("totalCompra");
const notificacion = document.getElementById("notificacion");
const botonConfirmar = document.getElementById("btnConfirmar");

// RECUPERAR CARRITO
function cargarCarrito() {
    try {
        const datos = JSON.parse(
            localStorage.getItem(CLAVE_CARRITO)
        );

        return Array.isArray(datos) ? datos : [];

    } catch (error) {
        return [];
    }
}

let carrito = cargarCarrito();

// FORMATO DE PRECIOS
function formatoPrecio(valor) {
    return new Intl.NumberFormat("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    }).format(Number(valor) || 0);
}

// NOTIFICACIONES
function mostrarNotificacion(mensaje) {
    notificacion.textContent = mensaje;
    notificacion.classList.add("mostrar");

    setTimeout(() => {
        notificacion.classList.remove("mostrar");
    }, 3500);
}

// MOSTRAR RESUMEN DE COMPRA
function mostrarResumen() {

    productosResumen.replaceChildren();

    if (carrito.length === 0) {

        const mensaje = document.createElement("p");
        mensaje.textContent = "Tu carrito está vacío.";

        productosResumen.appendChild(mensaje);

        subtotalCompra.textContent = formatoPrecio(0);
        totalCompra.textContent = formatoPrecio(0);

        botonConfirmar.disabled = true;

        return;
    }

    botonConfirmar.disabled = false;

    let subtotal = 0;

    carrito.forEach(item => {

        const cantidad = Number(item.cantidad);
        const precio = Number(item.precioVenta);

        const totalProducto = cantidad * precio;

        subtotal += totalProducto;

        const fila = document.createElement("div");
        fila.className = "producto-resumen";

        const informacion = document.createElement("div");

        const nombre = document.createElement("strong");
        nombre.textContent = item.nombre;

        const detalle = document.createElement("p");

        detalle.textContent =
            cantidad + " unidad(es) × " +
            formatoPrecio(precio);

        const importe = document.createElement("strong");
        importe.textContent = formatoPrecio(totalProducto);

        informacion.append(nombre, detalle);
        fila.append(informacion, importe);

        productosResumen.appendChild(fila);
    });

    subtotalCompra.textContent = formatoPrecio(subtotal);
    totalCompra.textContent = formatoPrecio(subtotal);
}

// PROCESAR COMPRA
async function procesarCompra() {

    if (carrito.length === 0) {

        mostrarNotificacion("Tu carrito está vacío.");

        return;
    }

    // DATOS DEL CLIENTE
    const cliente = {

        nombres: document.getElementById("nombres").value.trim(),

        apellidos: document.getElementById("apellidos").value.trim(),

        documento: document.getElementById("documento").value.trim(),

        telefono: document.getElementById("telefono").value.trim(),

        correo: document.getElementById("correo").value.trim(),

        direccion: document.getElementById("direccion").value.trim()
    };

    // VALIDAR MÉTODO DE PAGO
    const metodoPago = document.querySelector(
        'input[name="metodoPago"]:checked'
    );

    if (!metodoPago || metodoPago.value !== "SIMULADO") {

        mostrarNotificacion(
            "Selecciona el método de pago disponible."
        );

        return;
    }

    // PREPARAR DETALLES DE LA COMPRA
    const detalles = carrito.map(item => ({

        idProducto: Number(item.idProducto),

        cantidad: Number(item.cantidad)
    }));

    // VALIDAR PRODUCTOS
    const productosValidos = detalles.every(item =>

        Number.isInteger(item.idProducto) &&
        item.idProducto > 0 &&
        Number.isInteger(item.cantidad) &&
        item.cantidad > 0

    );

    if (!productosValidos) {

        mostrarNotificacion(
            "Hay productos inválidos en el carrito."
        );

        return;
    }

    // CONFIRMACIÓN DEL PAGO SIMULADO
    const confirmar = window.confirm(

        "PAGO SIMULADO\n\n" +

        "Esta es una demostración académica.\n" +

        "No se realizará ningún cobro real.\n\n" +

        "¿Deseas aprobar esta simulación y registrar tu compra?"

    );

    if (!confirmar) {

        mostrarNotificacion(
            "La compra no fue confirmada."
        );

        return;
    }

    // CONSTRUIR OBJETO DE COMPRA
    const compra = {

        cliente: cliente,

        detalles: detalles
    };

    // DESHABILITAR BOTÓN
    botonConfirmar.disabled = true;
    botonConfirmar.textContent = "Procesando compra...";

    try {

        // ENVIAR COMPRA AL BACKEND
        const respuesta = await fetch("/api/compras", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(compra)
        });

        const resultado = await respuesta.json().catch(() => null);

        // VALIDAR RESPUESTA
        if (!respuesta.ok) {

            const mensaje =
                resultado?.message ||
                resultado?.detail ||
                "No fue posible registrar la compra.";

            throw new Error(mensaje);
        }

        // GUARDAR INFORMACIÓN DE LA COMPRA
        const compraConfirmada = {

            idVenta: resultado.idVenta,

            total: resultado.total,

            productos: carrito.map(item => ({

                nombre: item.nombre,

                cantidad: item.cantidad,

                subtotal:
                    Number(item.precioVenta) *
                    Number(item.cantidad)

            }))
        };

        localStorage.setItem(

            CLAVE_COMPRA_CONFIRMADA,

            JSON.stringify(compraConfirmada)

        );

        // LIMPIAR CARRITO
        localStorage.removeItem(CLAVE_CARRITO);

        carrito = [];

        mostrarResumen();

        // REDIRIGIR A CONFIRMACIÓN
        window.location.href = "/confirmacion.html";

        return;

    } catch (error) {

        console.error(
            "Error al procesar la compra:",
            error
        );

        mostrarNotificacion(error.message);

    } finally {

        botonConfirmar.disabled = carrito.length === 0;

        botonConfirmar.textContent = "Confirmar compra";
    }
}

// ESCUCHAR ENVÍO DEL FORMULARIO
formulario.addEventListener("submit", function(event) {

    event.preventDefault();

    if (!formulario.checkValidity()) {

        formulario.reportValidity();

        return;
    }

    procesarCompra();
});

// INICIAR CHECKOUT
mostrarResumen();
