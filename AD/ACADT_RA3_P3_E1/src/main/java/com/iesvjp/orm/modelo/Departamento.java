package com.iesvjp.orm.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity // esta clase se guarda en la bd
@Table(name = "departamentos") // nombre de la tabla
public class Departamento {

    @Id // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // el id lo pone mysql
    private Long id;

    @Column(name = "nombre", nullable = false, length = 30) // obligatorio, max 30
    private String nombre;

    @Column(name = "localidad", nullable = false, length = 30) // obligatoria, max 30
    private String localidad;

    // aqui no hay lista de empleados, la relacion solo se ve desde Empleado

    protected Departamento() { // constructor vacio para jpa
    }

    public Departamento(String nombre, String localidad) {
        this.nombre = nombre;
        this.localidad = localidad;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    @Override
    public String toString() {
        return "Departamento[id=" + id + ", " + nombre + ", " + localidad + "]";
    }
}
