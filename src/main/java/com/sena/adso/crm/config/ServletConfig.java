
package com.sena.adso.crm.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sena.adso.crm.controller.PruebaServlet;

@Configuration
public class ServletConfig {

    @Bean
    public ServletRegistrationBean<PruebaServlet> pruebaServlet() {

        ServletRegistrationBean<PruebaServlet> registration =
                new ServletRegistrationBean<>(
                    new PruebaServlet(),
                    "/prueba-servlet"
                );

        registration.setName("pruebaServlet");

        return registration;
    }
}
