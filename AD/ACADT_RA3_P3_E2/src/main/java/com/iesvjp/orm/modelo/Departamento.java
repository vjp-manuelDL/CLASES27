package com.iesvjp.orm.modelo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "departamentos")
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 30)
    private String nombre;

    @Column(name = "localidad", nullable = false, length = 30)
    private String localidad;

    // un departamento -> muchos empleados, la relacion va en una tabla intermedia
    @OneToMany(cascade = CascadeType.ALL, // al guardar o borrar el departamento pasa lo mismo con sus empleados
            orphanRemoval = true) // si quito un empleado de la lista se borra de la bd
    @JoinTable(name = "departamento_empleados", // tabla intermedia
            joinColumns = @JoinColumn(name = "departamento_id"), // columna hacia esta tabla
            inverseJoinColumns = @JoinColumn(name = "empleado_id")) // columna hacia empleados
    private List<Empleado> empleados = new ArrayList<>(); // la inicializo para poder hacer add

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

    public List<Empleado> getEmpleados() { // con esto añado los empleados
        return empleados;
    }

    @Override
    public String toString() { // sin la lista para no cargarla sin querer
        return "Departamento[id=" + id + ", " + nombre + ", " + localidad + "]";
    }
}
