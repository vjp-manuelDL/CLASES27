package com.iesvjp.orm.modelo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

    // lado inverso: la clave externa la lleva Empleado en su atributo departamento
    @OneToMany(mappedBy = "departamento", // nombre del atributo en Empleado
            cascade = CascadeType.ALL, // al guardar o borrar el departamento pasa lo mismo con sus empleados
            orphanRemoval = true) // si quito un empleado de la lista se borra de la bd
    private List<Empleado> empleados = new ArrayList<>();

    protected Departamento() { // constructor vacio para jpa
    }

    public Departamento(String nombre, String localidad) {
        this.nombre = nombre;
        this.localidad = localidad;
    }

    // actualizo los dos lados: la lista y el departamento del empleado
    public void addEmpleado(Empleado e) {
        empleados.add(e);
        e.setDepartamento(this); // esto es lo que rellena departamento_id
    }

    // lo contrario: lo saco de la lista y le quito el departamento
    public void removeEmpleado(Empleado e) {
        empleados.remove(e);
        e.setDepartamento(null);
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

    public List<Empleado> getEmpleados() {
        return empleados;
    }

    @Override
    public String toString() { // sin la lista para no cargarla sin querer
        return "Departamento[id=" + id + ", " + nombre + ", " + localidad + "]";
    }
}
