package com.easyautomation.nexflow.modelo;

// aqui guardo los datos de un usuario de la app
public class Usuario {

    private String id;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String empresa;
    private Rol rol;
    private String fechaAlta;

    public Usuario() {
        this.rol = Rol.CLIENTE;
    }

    public Usuario(String id, String nombre, String apellidos, String email,
                   String telefono, String empresa, Rol rol, String fechaAlta) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.empresa = empresa;
        this.rol = rol;
        this.fechaAlta = fechaAlta;
    }

    // aqui junto nombre y apellidos para mostrarlo
    public String getNombreCompleto() {
        return (nombre + " " + (apellidos == null ? "" : apellidos)).trim();
    }

    // aqui saco las iniciales para el circulo del avatar
    public String getIniciales() {
        String a = nombre == null || nombre.isBlank() ? "?" : nombre.substring(0, 1);
        String b = apellidos == null || apellidos.isBlank() ? "" : apellidos.substring(0, 1);
        return (a + b).toUpperCase();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public String getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(String fechaAlta) { this.fechaAlta = fechaAlta; }
}
