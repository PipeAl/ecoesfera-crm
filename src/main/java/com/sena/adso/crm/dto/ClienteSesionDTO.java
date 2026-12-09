
package com.sena.adso.crm.dto;

public class ClienteSesionDTO {

    private Integer idCliente;
    private String nombres;
    private String apellidos;
    private String documento;
    private String correo;
    private String telefono;
    private String direccion;

    public ClienteSesionDTO() {
    }

    public ClienteSesionDTO(
            Integer idCliente,
            String nombres,
            String apellidos,
            String documento,
            String correo,
            String telefono,
            String direccion) {

        this.idCliente = idCliente;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.documento = documento;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDocumento() {
        return documento;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }
}
