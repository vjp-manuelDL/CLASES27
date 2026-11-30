package com.iesvjp.orm.modelo;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "alumnos")
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "apellidos", nullable = false, length = 80)
    private String apellidos;

    @Column(name = "email", nullable = false, unique = true, length = 100) // no se puede repetir
    private String email;

    // lado inverso de la many to many, la tabla intermedia la define Curso
    @ManyToMany(mappedBy = "alumnos")
    private Set<Curso> cursos = new HashSet<>();

    // lado inverso del one to one, la clave externa esta en carnets.alumno_id
    // cascade ALL: al guardar o borrar el alumno pasa lo mismo con su carnet
    @OneToOne(mappedBy = "alumno", cascade = CascadeType.ALL)
    private Carnet carnet;

    protected Alumno() { // constructor vacio para jpa
    }

    public Alumno(String nombre, String apellidos, String email) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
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

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Curso> getCursos() {
        return cursos;
    }

    public Carnet getCarnet() {
        return carnet;
    }

    // pongo el carnet y tambien le pongo el alumno al carnet (los dos lados)
    public void setCarnet(Carnet carnet) {
        this.carnet = carnet;
        if (carnet != null) {
            carnet.setAlumno(this); // esto rellena alumno_id
        }
    }

    @Override
    public String toString() {
        return "Alumno[id=" + id + ", " + nombre + " " + apellidos + ", " + email + "]";
    }
}
