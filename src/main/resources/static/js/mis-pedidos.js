
const formularioHistorial = document.getElementById("formularioHistorial");
const contenedorHistorial = document.getElementById("contenedorHistorial");
const notificacion = document.getElementById("notificacion");
const btnConsultar = document.getElementById("btnConsultar");

// Formato de precios
function formatoPrecio(valor) {
    return new Intl.NumberFormat("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    }).format(Number(valor) || 0);
}

// Formato de fechas
function formatoFecha(fecha) {
    if (!fecha) return "Fecha no disponible";

    const fechaCompra = new Date(fecha);

    if (isNaN(fechaCompra.getTime())) {
        return "Fecha no disponible";
    }

    return fechaCompra.toLocaleString("es-CO", {
        dateStyle: "long",
        timeStyle: "short"
    });
}

// Notificaciones
function mostrarNotificacion(mensaje, tipo) {
    notificacion.textContent = mensaje;
    notificacion.className = `notificacion ${tipo}`;
}

// Cuando no existen compras
function mostrarSinCompras() {
    contenedorHistorial.innerHTML = `
        <div class="mensaje-inicial">
            <span>◈</span>
            <p>Por el momento no tienes compras registradas.</p>
        </div>
    `;
}

// Crear tarjeta de compra
function crearTarjetaCompra(compra) {

    const tarjeta = document.createElement("article");
    tarjeta.className = "compra-card";

    // Encabezado
    const encabezado = document.createElement("div");
    encabezado.className = "compra-encabezado";

    const informacion = document.createElement("div");

    const numero = document.createElement("h4");
    numero.textContent = `Pedido #${compra.idVenta}`;

    const fecha = document.createElement("p");
    fecha.textContent = formatoFecha(compra.fecha);

    informacion.append(numero, fecha);

    const estado = document.createElement("span");
    estado.className = "estado-compra";
    estado.textContent = "Compra registrada";

    encabezado.append(informacion, estado);

    // Resumen
    const resumen = document.createElement("div");
    resumen.className = "compra-resumen";

    const totalResumen = document.createElement("div");

    const etiquetaTotal = document.createElement("span");
    etiquetaTotal.textContent = "Total de la compra";

    const valorTotal = document.createElement("strong");
    valorTotal.textContent = formatoPrecio(compra.total);

    totalResumen.append(etiquetaTotal, valorTotal);

    // Botón de detalles
    const btnDetalles = document.createElement("button");
    btnDetalles.type = "button";
    btnDetalles.className = "btn-detalles";
    btnDetalles.textContent = "Ver detalles ↓";

    resumen.append(totalResumen, btnDetalles);

    // Contenido desplegable
    const contenidoDetalles = document.createElement("div");
    contenidoDetalles.className = "contenido-detalles";
    contenidoDetalles.hidden = true;

    const listaProductos = document.createElement("div");
    listaProductos.className = "lista-productos-compra";

    if (Array.isArray(compra.detalles)) {

        compra.detalles.forEach(producto => {

            const fila = document.createElement("div");
            fila.className = "producto-compra";

            const imagen = document.createElement("img");

            imagen.src = producto.imagen
                ? `/img/${producto.imagen}`
                : "/img/icono.jpeg";

            imagen.alt = producto.nombreProducto || "Producto";

            imagen.onerror = function () {
                this.onerror = null;
                this.src = "/img/icono.jpeg";
            };

            const datos = document.createElement("div");
            datos.className = "datos-producto-compra";

            const nombre = document.createElement("strong");
            nombre.textContent =
                producto.nombreProducto || "Producto no disponible";

            const cantidad = document.createElement("span");
            cantidad.textContent = `Cantidad: ${producto.cantidad}`;

            datos.append(nombre, cantidad);

            const subtotal = document.createElement("strong");
            subtotal.className = "subtotal-producto";
            subtotal.textContent = formatoPrecio(producto.subtotal);

            fila.append(imagen, datos, subtotal);
            listaProductos.appendChild(fila);
        });
    }

    contenidoDetalles.appendChild(listaProductos);

    // Abrir y cerrar detalles
    btnDetalles.addEventListener("click", function () {

        const mostrar = contenidoDetalles.hidden;

        contenidoDetalles.hidden = !mostrar;

        btnDetalles.textContent = mostrar
            ? "Ocultar detalles ↑"
            : "Ver detalles ↓";
    });

    tarjeta.append(encabezado, resumen, contenidoDetalles);

    return tarjeta;
}

// Mostrar historial
function mostrarHistorial(historial) {

    contenedorHistorial.replaceChildren();

    if (!Array.isArray(historial) || historial.length === 0) {

        mostrarSinCompras();

        mostrarNotificacion(
            "El cliente fue encontrado, pero todavía no tiene compras registradas.",
            "exito"
        );

        return;
    }

    historial.forEach(compra => {
        contenedorHistorial.appendChild(
            crearTarjetaCompra(compra)
        );
    });

    mostrarNotificacion(
        `Se encontraron ${historial.length} compra(s) registradas.`,
        "exito"
    );
}

// Consultar historial
formularioHistorial.addEventListener("submit", async function (evento) {

    evento.preventDefault();

    const documento = document.getElementById("documento").value.trim();
    const correo = document.getElementById("correo").value.trim();

    if (!documento || !correo) {

        mostrarNotificacion(
            "Debes ingresar el documento y el correo electrónico.",
            "error"
        );

        return;
    }

    btnConsultar.disabled = true;
    btnConsultar.textContent = "Consultando...";

    mostrarNotificacion("", "");
    contenedorHistorial.replaceChildren();

    try {

        const respuesta = await fetch("/api/ventas/historial", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                documento: documento,
                correo: correo
            })
        });

        const textoRespuesta = await respuesta.text();

        let datos;

        try {
            datos = textoRespuesta ? JSON.parse(textoRespuesta) : null;
        } catch {
            throw new Error("El servidor devolvió una respuesta que no es válida.");
        }

        console.log("Estado de la consulta:", respuesta.status);
        console.log("Datos recibidos:", datos);

        if (!respuesta.ok) {

            throw new Error(
                datos?.message ||
                datos?.detail ||
                "No fue posible consultar el historial."
            );
        }

        mostrarHistorial(datos);

    } catch (error) {

        console.error("Error al consultar historial:", error);

        mostrarNotificacion(
            error.message || "Ocurrió un error al consultar las compras.",
            "error"
        );

        contenedorHistorial.innerHTML = `
            <div class="mensaje-inicial">
                <span>!</span>
                <p>No fue posible cargar el historial de compras.</p>
            </div>
        `;

    } finally {

        btnConsultar.disabled = false;
        btnConsultar.innerHTML =
            'Consultar historial <span>→</span>';
    }
});
