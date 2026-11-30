package com.iesvjp.orm.modelo;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "carnets")
public class Carnet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 10) // obligatorio, unico, 10 caracteres
    private String numero;

    @Column(name = "fecha_expedicion", nullable = false) // LocalDate -> date
    private LocalDate fechaExpedicion;

    // lado propietario del one to one: la clave externa va en carnets
    @OneToOne
    @JoinColumn(name = "alumno_id")
    private Alumno alumno;

    protected Carnet() { // constructor vacio para jpa
    }

    public Carnet(String numero, LocalDate fechaExpedicion) {
        this.numero = numero;
        this.fechaExpedicion = fechaExpedicion;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getFechaExpedicion() {
        return fechaExpedicion;
    }

    public void setFechaExpedicion(LocalDate fechaExpedicion) {
        this.fechaExpedicion = fechaExpedicion;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) { // lo usa setCarnet de Alumno
        this.alumno = alumno;
    }

    @Override
    public String toString() {
        return "Carnet[" + numero + ", expedido el " + fechaExpedicion + "]";
    }
}
