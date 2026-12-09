
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Resultado - Ecoesfera CRM</title>
    <style>
        body {
            background: #071410;
            color: #f2fff8;
            font-family: Arial;
            text-align: center;
            padding-top: 100px;
        }

        .contenedor {
            background: #10251c;
            padding: 35px;
            margin: auto;
            max-width: 450px;
            border-radius: 15px;
        }

        h1 {
            color: #20d49a;
        }

        a {
            color: #72f0bd;
        }
    </style>
</head>
<body>
    <div class="contenedor">
        <h1>¡Registro recibido!</h1>

        <p>Bienvenido a Ecoesfera CRM.</p>

        <h2>
            ${param.nombre}
        </h2>

        <p>El formulario fue procesado mediante POST.</p>

        <a href="/prueba-servlet.html">Volver al formulario</a>
    </div>
</body>
</html>
