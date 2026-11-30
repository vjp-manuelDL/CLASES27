package com.iesvjp.orm.modelo;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 60) // no puede haber dos cursos con el mismo nombre
    private String nombre;

    @Column(name = "horas", nullable = false)
    private Integer horas;

    // muchos cursos -> un profesor, lado propietario (cursos.profesor_id)
    @ManyToOne
    @JoinColumn(name = "profesor_id")
    private Profesor profesor;

    // muchos cursos <-> muchos alumnos, lado propietario: aqui se define la tabla intermedia
    // sin cascade: si borro un curso no quiero que se borren sus alumnos
    @ManyToMany
    @JoinTable(name = "curso_alumno", // tabla intermedia
            joinColumns = @JoinColumn(name = "curso_id"), // columna hacia cursos
            inverseJoinColumns = @JoinColumn(name = "alumno_id")) // columna hacia alumnos
    private Set<Alumno> alumnos = new HashSet<>(); // Set para que un alumno no este dos veces

    protected Curso() { // constructor vacio para jpa
    }

    public Curso(String nombre, Integer horas) {
        this.nombre = nombre;
        this.horas = horas;
    }

    // matricular: actualizo los dos lados
    public void addAlumno(Alumno a) {
        alumnos.add(a);
        a.getCursos().add(this);
    }

    // anular matricula
    public void removeAlumno(Alumno a) {
        alumnos.remove(a);
        a.getCursos().remove(this);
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

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
        this.horas = horas;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) { // lo usan addCurso y removeCurso de Profesor
        this.profesor = profesor;
    }

    public Set<Alumno> getAlumnos() {
        return alumnos;
    }

    @Override
    public String toString() {
        return "Curso[id=" + id + ", " + nombre + ", " + horas + " horas]";
    }
}
