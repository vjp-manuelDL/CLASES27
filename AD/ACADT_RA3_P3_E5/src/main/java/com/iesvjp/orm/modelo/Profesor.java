package com.iesvjp.orm.modelo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "profesores")
public class Profesor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    @Column(name = "especialidad", nullable = false, length = 40)
    private String especialidad;

    // lado inverso, la clave externa la tiene Curso (profesor_id)
    // sin cascade: si borro un profesor no quiero que se borren sus cursos
    @OneToMany(mappedBy = "profesor")
    private List<Curso> cursos = new ArrayList<>();

    protected Profesor() { // constructor vacio para jpa
    }

    public Profesor(String nombre, String especialidad) {
        this.nombre = nombre;
        this.especialidad = especialidad;
    }

    // actualizo los dos lados
    public void addCurso(Curso c) {
        cursos.add(c);
        c.setProfesor(this); // esto rellena profesor_id
    }

    public void removeCurso(Curso c) {
        cursos.remove(c);
        c.setProfesor(null);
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

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public List<Curso> getCursos() {
        return cursos;
    }

    @Override
    public String toString() {
        return "Profesor[id=" + id + ", " + nombre + ", " + especialidad + "]";
    }
}
