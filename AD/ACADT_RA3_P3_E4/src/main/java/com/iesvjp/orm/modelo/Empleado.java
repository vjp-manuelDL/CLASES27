package com.iesvjp.orm.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

    @Column(name = "apellido", nullable = false, length = 40)
    private String apellido;

    @Column(name = "oficio", nullable = false, length = 20)
    private String oficio;

    @Column(name = "salario", nullable = false)
    private Double salario;

    // lado propietario: aqui esta la clave externa
    @ManyToOne
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    // paso 7: la misma columna mapeada otra vez como numero
    // sin insertable y updatable a false da el error "Column 'departamento_id' is duplicated"
    // asi solo se puede leer, quien escribe la columna es el atributo departamento
    @Column(name = "departamento_id", insertable = false, updatable = false)
    private Long idDepartamento;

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

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public Long getIdDepartamento() { // solo getter, no se escribe
        return idDepartamento;
    }

    @Override
    public String toString() { // sin el departamento para no hacer un bucle con su lista
        return "Empleado[id=" + id + ", " + apellido + ", " + oficio + ", " + salario + "]";
    }
}
