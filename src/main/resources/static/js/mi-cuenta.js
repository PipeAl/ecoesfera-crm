
document.addEventListener("DOMContentLoaded", () => {

    // ==========================================
    // ELEMENTOS HTML
    // ==========================================

    const pestanaLogin = document.getElementById("pestanaLogin");
    const pestanaRegistro = document.getElementById("pestanaRegistro");

    const formularioLogin = document.getElementById("formularioLogin");
    const formularioRegistro = document.getElementById("formularioRegistro");
    const formularioRecuperacion = document.getElementById("formularioRecuperacion");

    const perfilCliente = document.getElementById("perfilCliente");
    const pestanas = document.querySelector(".pestanas");

    const mensajeLogin = document.getElementById("mensajeLogin");
    const mensajeRegistro = document.getElementById("mensajeRegistro");
    const mensajeRecuperacion = document.getElementById("mensajeRecuperacion");
    const mensajePerfil = document.getElementById("mensajePerfil");
    const mensajeEditarPerfil = document.getElementById("mensajeEditarPerfil");

    const botonCerrarSesion = document.getElementById("botonCerrarSesion");

    const enlaceRecuperar = document.getElementById("enlaceRecuperar");
    const volverLogin = document.getElementById("volverLogin");

    // ELEMENTOS DE EDICIÓN DEL PERFIL
    const vistaPerfil = document.getElementById("vistaPerfil");

    const formularioEditarPerfil =
        document.getElementById("formularioEditarPerfil");

    const botonEditarPerfil =
        document.getElementById("botonEditarPerfil");

    const botonCancelarEdicion =
        document.getElementById("botonCancelarEdicion");

    const botonGuardarPerfil =
        document.getElementById("botonGuardarPerfil");

    const nombresPerfilEditar =
        document.getElementById("nombresPerfilEditar");

    const apellidosPerfilEditar =
        document.getElementById("apellidosPerfilEditar");

    const documentoPerfilEditar =
        document.getElementById("documentoPerfilEditar");

    const correoPerfilEditar =
        document.getElementById("correoPerfilEditar");

    const telefonoPerfilEditar =
        document.getElementById("telefonoPerfilEditar");

    const direccionPerfilEditar =
        document.getElementById("direccionPerfilEditar");


    // ==========================================
    // CAMBIAR ENTRE FORMULARIOS
    // ==========================================

    function mostrarLogin() {

        pestanaLogin.classList.add("activa");
        pestanaRegistro.classList.remove("activa");

        formularioLogin.classList.remove("oculto");
        formularioRegistro.classList.add("oculto");
        formularioRecuperacion.classList.add("oculto");
        perfilCliente.classList.add("oculto");

        formularioEditarPerfil.classList.add("oculto");
        vistaPerfil.classList.remove("oculto");

        pestanas.classList.remove("oculto");

        mensajeLogin.textContent = "";
        mensajeRegistro.textContent = "";
        mensajeRecuperacion.textContent = "";
        mensajePerfil.textContent = "";
        mensajeEditarPerfil.textContent = "";
    }

    function mostrarRegistro() {

        pestanaLogin.classList.remove("activa");
        pestanaRegistro.classList.add("activa");

        formularioLogin.classList.add("oculto");
        formularioRegistro.classList.remove("oculto");
        formularioRecuperacion.classList.add("oculto");
        perfilCliente.classList.add("oculto");

        formularioEditarPerfil.classList.add("oculto");
        vistaPerfil.classList.remove("oculto");

        pestanas.classList.remove("oculto");

        mensajeLogin.textContent = "";
        mensajeRegistro.textContent = "";
        mensajeRecuperacion.textContent = "";
    }

    function mostrarRecuperacion() {

        formularioLogin.classList.add("oculto");
        formularioRegistro.classList.add("oculto");
        formularioRecuperacion.classList.remove("oculto");
        perfilCliente.classList.add("oculto");

        pestanas.classList.add("oculto");

        mensajeLogin.textContent = "";
        mensajeRecuperacion.textContent = "";

        formularioRecuperacion.reset();
    }

    pestanaLogin.addEventListener("click", mostrarLogin);
    pestanaRegistro.addEventListener("click", mostrarRegistro);

    enlaceRecuperar.addEventListener("click", mostrarRecuperacion);
    volverLogin.addEventListener("click", mostrarLogin);


    // ==========================================
    // MOSTRAR MENSAJES
    // ==========================================

    function mostrarMensaje(elemento, mensaje, tipo) {

        elemento.textContent = mensaje;

        elemento.style.color =
            tipo === "error" ? "#ff8585" : "#7cfc00";
    }

    // Obtener mensaje de error del servidor
    async function obtenerMensajeError(respuesta, mensajePredeterminado) {

        try {

            const datos = await respuesta.json();

            return datos.detail ||
                datos.message ||
                datos.mensaje ||
                mensajePredeterminado;

        } catch (error) {

            return mensajePredeterminado;
        }
    }


    // ==========================================
    // MOSTRAR PERFIL DEL CLIENTE
    // ==========================================

    function mostrarPerfil(cliente) {

        formularioLogin.classList.add("oculto");
        formularioRegistro.classList.add("oculto");
        formularioRecuperacion.classList.add("oculto");

        perfilCliente.classList.remove("oculto");
        pestanas.classList.add("oculto");

        vistaPerfil.classList.remove("oculto");
        formularioEditarPerfil.classList.add("oculto");

        const nombreCompleto =
            `${cliente.nombres || ""} ${cliente.apellidos || ""}`.trim();

        document.getElementById("nombrePerfil").textContent =
            nombreCompleto || "-";

        document.getElementById("documentoPerfil").textContent =
            cliente.documento || "-";

        document.getElementById("correoPerfil").textContent =
            cliente.correo || "-";

        document.getElementById("telefonoPerfil").textContent =
            cliente.telefono || "-";

        document.getElementById("direccionPerfil").textContent =
            cliente.direccion || "-";

        document.getElementById("inicialCliente").textContent =
            (cliente.nombres || "E").charAt(0).toUpperCase();

        // Cargar información actual en el formulario de edición
        nombresPerfilEditar.value = cliente.nombres || "";
        apellidosPerfilEditar.value = cliente.apellidos || "";
        documentoPerfilEditar.value = cliente.documento || "";
        correoPerfilEditar.value = cliente.correo || "";
        telefonoPerfilEditar.value = cliente.telefono || "";
        direccionPerfilEditar.value = cliente.direccion || "";

        mensajePerfil.textContent = "";
        mensajeEditarPerfil.textContent = "";
    }


    // ==========================================
    // EDITAR PERFIL
    // ==========================================

    botonEditarPerfil.addEventListener("click", () => {

        // Mostrar los datos actuales en el formulario
        vistaPerfil.classList.add("oculto");
        formularioEditarPerfil.classList.remove("oculto");

        mensajeEditarPerfil.textContent = "";
    });


    // ==========================================
    // CANCELAR EDICIÓN
    // ==========================================

    botonCancelarEdicion.addEventListener("click", () => {

        // Volver a mostrar la información del perfil
        vistaPerfil.classList.remove("oculto");
        formularioEditarPerfil.classList.add("oculto");

        // Limpiar mensajes
        mensajeEditarPerfil.textContent = "";
    });


    // ==========================================
    // GUARDAR CAMBIOS DEL PERFIL
    // ==========================================

    formularioEditarPerfil.addEventListener("submit", async (evento) => {

        evento.preventDefault();

        const datos = {

            nombres: nombresPerfilEditar.value.trim(),

            apellidos: apellidosPerfilEditar.value.trim(),

            correo: correoPerfilEditar.value.trim(),

            telefono: telefonoPerfilEditar.value.trim(),

            direccion: direccionPerfilEditar.value.trim()
        };

        if (
            !datos.nombres ||
            !datos.apellidos ||
            !datos.correo
        ) {

            mostrarMensaje(
                mensajeEditarPerfil,
                "Los nombres, apellidos y correo son obligatorios.",
                "error"
            );

            return;
        }

        botonGuardarPerfil.disabled = true;
        botonGuardarPerfil.textContent = "Guardando cambios...";

        try {

            const respuesta = await fetch("/api/cuenta/perfil", {

                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(datos)

            });

            if (!respuesta.ok) {

                if (respuesta.status === 401) {

                    throw new Error(
                        "Tu sesión ha expirado. Inicia sesión nuevamente."
                    );
                }

                if (respuesta.status === 409) {

                    throw new Error(
                        "Ese correo electrónico ya está registrado por otro cliente."
                    );
                }

                if (respuesta.status === 400) {

                    const mensaje = await obtenerMensajeError(
                        respuesta,
                        "Verifica los datos ingresados."
                    );

                    throw new Error(mensaje);
                }

                if (respuesta.status === 403) {

                    throw new Error(
                        "No tienes autorización para actualizar este perfil."
                    );
                }

                const mensaje = await obtenerMensajeError(
                    respuesta,
                    "No fue posible actualizar tu perfil."
                );

                throw new Error(mensaje);
            }

            const clienteActualizado = await respuesta.json();

            // Actualizar la información visible del perfil
            mostrarPerfil(clienteActualizado);

            mostrarMensaje(
                mensajePerfil,
                "¡Tus datos personales se actualizaron correctamente!",
                "exito"
            );

        } catch (error) {

            mostrarMensaje(
                mensajeEditarPerfil,
                error.message,
                "error"
            );

        } finally {

            botonGuardarPerfil.disabled = false;
            botonGuardarPerfil.textContent = "Guardar cambios";
        }
    });


    // ==========================================
    // INICIAR SESIÓN
    // ==========================================

    formularioLogin.addEventListener("submit", async (evento) => {

        evento.preventDefault();

        const boton =
            formularioLogin.querySelector("button[type='submit']");

        boton.disabled = true;
        boton.textContent = "Ingresando...";

        const datos = {

            correo: document.getElementById("correoLogin").value.trim(),

            password: document.getElementById("passwordLogin").value
        };

        try {

            const respuesta = await fetch("/api/cuenta/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(datos)
            });

            if (!respuesta.ok) {

                if (respuesta.status === 401 || respuesta.status === 403) {

                    throw new Error(
                        "Correo o contraseña incorrectos, o cuenta inactiva."
                    );
                }

                throw new Error(
                    "No fue posible iniciar sesión. Intenta nuevamente."
                );
            }

            const cliente = await respuesta.json();

            formularioLogin.reset();

            mostrarPerfil(cliente);

        } catch (error) {

            mostrarMensaje(mensajeLogin, error.message, "error");

        } finally {

            boton.disabled = false;
            boton.textContent = "Iniciar sesión";
        }
    });


    // ==========================================
    // REGISTRAR CLIENTE NUEVO
    // ==========================================

    formularioRegistro.addEventListener("submit", async (evento) => {

        evento.preventDefault();

        const boton =
            formularioRegistro.querySelector("button[type='submit']");

        const password =
            document.getElementById("passwordRegistro").value;

        const confirmarPassword =
            document.getElementById("confirmarPasswordRegistro").value;

        if (password.length < 8) {

            mostrarMensaje(
                mensajeRegistro,
                "La contraseña debe tener mínimo 8 caracteres.",
                "error"
            );

            return;
        }

        if (password !== confirmarPassword) {

            mostrarMensaje(
                mensajeRegistro,
                "Las contraseñas no coinciden.",
                "error"
            );

            return;
        }

        const datos = {

            nombres: document.getElementById("nombresRegistro").value.trim(),

            apellidos: document.getElementById("apellidosRegistro").value.trim(),

            documento: document.getElementById("documentoRegistro").value.trim(),

            correo: document.getElementById("correoRegistro").value.trim(),

            telefono: document.getElementById("telefonoRegistro").value.trim(),

            direccion: document.getElementById("direccionRegistro").value.trim(),

            password: password
        };

        boton.disabled = true;
        boton.textContent = "Creando cuenta...";

        try {

            const respuesta = await fetch("/api/cuenta/registro", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(datos)
            });

            if (!respuesta.ok) {

                if (respuesta.status === 409) {

                    throw new Error(
                        "Ya existe un cliente con ese documento o correo electrónico."
                    );
                }

                if (respuesta.status === 400) {

                    throw new Error(
                        "Verifica los datos ingresados y la contraseña."
                    );
                }

                throw new Error(
                    "No fue posible crear tu cuenta. Intenta nuevamente."
                );
            }

            const cliente = await respuesta.json();

            formularioRegistro.reset();

            mostrarPerfil(cliente);

        } catch (error) {

            mostrarMensaje(mensajeRegistro, error.message, "error");

        } finally {

            boton.disabled = false;
            boton.textContent = "Crear mi cuenta";
        }
    });


    // ==========================================
    // RECUPERAR CONTRASEÑA
    // ==========================================

    formularioRecuperacion.addEventListener("submit", async (evento) => {

        evento.preventDefault();

        const boton =
            formularioRecuperacion.querySelector("button[type='submit']");

        const documento =
            document.getElementById("documentoRecuperacion").value.trim();

        const correo =
            document.getElementById("correoRecuperacion").value.trim();

        const nuevaPassword =
            document.getElementById("nuevaPassword").value;

        const confirmarPassword =
            document.getElementById("confirmarNuevaPassword").value;

        if (nuevaPassword.length < 8) {

            mostrarMensaje(
                mensajeRecuperacion,
                "La contraseña debe tener mínimo 8 caracteres.",
                "error"
            );

            return;
        }

        if (nuevaPassword !== confirmarPassword) {

            mostrarMensaje(
                mensajeRecuperacion,
                "Las contraseñas no coinciden.",
                "error"
            );

            return;
        }

        const datos = {

            documento: documento,

            correo: correo,

            nuevaPassword: nuevaPassword
        };

        boton.disabled = true;
        boton.textContent = "Restableciendo...";

        try {

            const respuesta = await fetch(
                "/api/cuenta/recuperar-password",
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(datos)
                }
            );

            if (!respuesta.ok) {

                if (respuesta.status === 400) {

                    throw new Error(
                        "No encontramos un cliente con esos datos. Verifica el documento y el correo."
                    );
                }

                if (respuesta.status === 403) {

                    throw new Error(
                        "Esta cuenta no puede recuperar su contraseña."
                    );
                }

                throw new Error(
                    "No fue posible restablecer la contraseña. Intenta nuevamente."
                );
            }

            formularioRecuperacion.reset();

            mostrarMensaje(
                mensajeRecuperacion,
                "¡Contraseña restablecida correctamente! Ya puedes iniciar sesión.",
                "exito"
            );

            boton.disabled = true;
            boton.textContent = "Contraseña actualizada";

            setTimeout(() => {
                mostrarLogin();
            }, 2500);

        } catch (error) {

            mostrarMensaje(
                mensajeRecuperacion,
                error.message,
                "error"
            );

        } finally {

            if (
                !boton.disabled ||
                boton.textContent !== "Contraseña actualizada"
            ) {

                boton.disabled = false;
                boton.textContent = "Restablecer contraseña";
            }
        }
    });


    // ==========================================
    // CERRAR SESIÓN
    // ==========================================

    botonCerrarSesion.addEventListener("click", async () => {

        botonCerrarSesion.disabled = true;
        botonCerrarSesion.textContent = "Cerrando sesión...";

        try {

            const respuesta = await fetch("/api/cuenta/logout", {

                method: "POST"
            });

            if (!respuesta.ok) {

                throw new Error(
                    "No fue posible cerrar la sesión."
                );
            }

            perfilCliente.classList.add("oculto");
            pestanas.classList.remove("oculto");

            mostrarLogin();

            formularioLogin.reset();
            formularioRegistro.reset();
            formularioRecuperacion.reset();
            formularioEditarPerfil.reset();

            mostrarMensaje(
                mensajeLogin,
                "Has cerrado sesión correctamente.",
                "exito"
            );

        } catch (error) {

            mostrarMensaje(
                mensajePerfil,
                error.message,
                "error"
            );

        } finally {

            botonCerrarSesion.disabled = false;
            botonCerrarSesion.textContent = "Cerrar sesión";
        }
    });


    // ==========================================
    // COMPROBAR SESIÓN AL ABRIR LA PÁGINA
    // ==========================================

    async function comprobarSesion() {

        try {

            const respuesta = await fetch("/api/cuenta/sesion");

            if (respuesta.ok) {

                const cliente = await respuesta.json();

                mostrarPerfil(cliente);

            } else {

                mostrarLogin();
            }

        } catch (error) {

            mostrarLogin();

            mostrarMensaje(
                mensajeLogin,
                "No fue posible conectar con el servidor.",
                "error"
            );
        }
    }

    comprobarSesion();

});
