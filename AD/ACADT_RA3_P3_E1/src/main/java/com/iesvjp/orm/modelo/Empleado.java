package com.iesvjp.orm.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "empleados")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "apellido", nullable = false, length = 40) // obligatorio, max 40
    private String apellido;

    @Column(name = "oficio", nullable = false, length = 20) // obligatorio, max 20
    private String oficio;

    @Column(name = "salario", nullable = false) // obligatorio
    private Double salario;

    // muchos empleados -> un departamento, la clave externa va en empleados
    @ManyToOne
    @JoinColumn(name = "departamento_id", // columna de la clave externa
            foreignKey = @ForeignKey(name = "fk_empleado_departamento")) // nombre de la restriccion
    private Departamento departamento;

    protected Empleado() { // constructor vacio para jpa
    }

    public Empleado(String apellido, String oficio, Double salario) {
        this.apellido = apellido;
        this.oficio = oficio;
        this.salario = salario;
    }

    public Long getId() {
        return id;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getOficio() {
        return oficio;
    }

    public void setOficio(String oficio) {
        this.oficio = oficio;
    }

    public Double getSalario() {
        return salario;
    }

    public void setSalario(Double salario) {
        this.salario = salario;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) { // con esto le pongo su departamento
        this.departamento = departamento;
    }

    @Override
    public String toString() {
        return "Empleado[id=" + id + ", " + apellido + ", " + oficio + ", " + salario + "]";
    }
}
