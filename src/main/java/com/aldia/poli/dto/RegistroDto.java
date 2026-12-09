package com.aldia.poli.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistroDto {
    @NotBlank @Size(max = 255) private String nombre;
    @NotBlank @Size(max = 255) private String apellido;
    @NotBlank @Email @Size(max = 254) private String correo;
    @NotBlank @Size(min = 8, max = 72)
    @Pattern(regexp = "(?=.*[a-zA-Z])(?=.*[0-9]).*", message = "Debe incluir una letra y un número.")
    private String clave;
    @NotBlank @Size(max = 255) private String programaAcademico;
    @Size(max = 255) private String sede;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre == null ? null : nombre.strip(); }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido == null ? null : apellido.strip(); }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo == null ? null : correo.strip(); }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getProgramaAcademico() { return programaAcademico; }
    public void setProgramaAcademico(String programaAcademico) { this.programaAcademico = programaAcademico == null ? null : programaAcademico.strip(); }
    public String getSede() { return sede; }
    public void setSede(String sede) { this.sede = sede == null ? null : sede.strip(); }
}
