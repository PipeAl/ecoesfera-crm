
package com.sena.adso.crm.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "pruebaServlet", urlPatterns = "/prueba-servlet")
public class PruebaServlet extends HttpServlet {

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        response.getWriter().println(
            "<h1>Ecoesfera CRM</h1>" +
            "<p>Servlet GET funcionando correctamente.</p>" +
            "<a href='/prueba-servlet.html'>Volver</a>"
        );
    }

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        request.setCharacterEncoding("UTF-8");

        String nombre = request.getParameter("nombre");

        response.sendRedirect(
            "/prueba-jsp?nombre=" +
            URLEncoder.encode(
                nombre == null ? "" : nombre,
                StandardCharsets.UTF_8
            )
        );
    }
}
