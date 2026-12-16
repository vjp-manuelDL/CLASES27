package com.iesvjp.orm;

import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;

import com.iesvjp.orm.modelo.Alumno;
import com.iesvjp.orm.modelo.Carnet;
import com.iesvjp.orm.modelo.Curso;
import com.iesvjp.orm.modelo.Profesor;
import com.iesvjp.orm.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

// aqui va todo lo que usa el EntityManager, el menu esta en AcademiaApp
public class GestorAcademia {

    // datos de ejemplo al arrancar
    public void insertarEjemplos() {
        Profesor marcos = new Profesor("Marcos Fernández", "Informática");
        Profesor lucia = new Profesor("Lucía Martín", "Inglés");

        Curso java = new Curso("Java básico", 40);
        Curso bd = new Curso("Bases de datos", 60);
        Curso ingles = new Curso("Inglés técnico", 30);
        marcos.addCurso(java); // los dos lados
        marcos.addCurso(bd);
        lucia.addCurso(ingles);

        Alumno ana = nuevoAlumno("Ana", "Ruiz Pérez", "ana@correo.com", "C000000001");
        Alumno luis = nuevoAlumno("Luis", "García Gil", "luis@correo.com", "C000000002");
        Alumno marta = nuevoAlumno("Marta", "López Díaz", "marta@correo.com", "C000000003");
        Alumno pablo = nuevoAlumno("Pablo", "Sanz Mora", "pablo@correo.com", "C000000004"); // este sin matricular

        // matriculas
        java.addAlumno(ana);
        java.addAlumno(luis);
        bd.addAlumno(ana);
        ingles.addAlumno(marta);

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(marcos); // sin cascade, asi que guardo cada cosa
            em.persist(lucia);
            em.persist(java); // profesor_id ya tiene valor
            em.persist(bd);
            em.persist(ingles);
            em.persist(ana); // el carnet se guarda solo por el cascade
            em.persist(luis);
            em.persist(marta);
            em.persist(pablo);
            tx.commit(); // aqui se rellenan las filas de curso_alumno
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 1
    public Long altaProfesor(String nombre, String especialidad) {
        Profesor p = new Profesor(nombre, especialidad);
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(p);
            tx.commit();
            return p.getId();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 2, si el profesor no existe no se guarda nada
    public Long altaCurso(String nombre, Integer horas, Long idProfesor) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Profesor p = em.find(Profesor.class, idProfesor);
            if (p == null) {
                throw new IllegalArgumentException("No existe ningún profesor con id " + idProfesor);
            }
            Curso c = new Curso(nombre, horas);
            p.addCurso(c); // los dos lados
            em.persist(c); // insert con profesor_id
            tx.commit();
            return c.getId();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback(); // deshago
            }
            if (esDuplicado(e)) {
                throw new IllegalArgumentException("Ya existe un curso llamado " + nombre);
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 3, un solo persist: el carnet va por el cascade
    public Long altaAlumno(String nombre, String apellidos, String email, String numeroCarnet) {
        Alumno a = nuevoAlumno(nombre, apellidos, email, numeroCarnet);
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(a); // insert del alumno y despues del carnet
            tx.commit();
            return a.getId();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            if (esDuplicado(e)) {
                throw new IllegalArgumentException("Ya existe un alumno con ese email o un carnet con ese número");
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 4, devuelve false si ya estaba matriculado
    public boolean matricular(Long idAlumno, Long idCurso) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Alumno a = buscarAlumno(em, idAlumno);
            Curso c = buscarCurso(em, idCurso);
            if (c.getAlumnos().contains(a)) { // ya esta en el curso
                tx.rollback();
                return false;
            }
            c.addAlumno(a); // insert en curso_alumno al hacer commit
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 5, devuelve false si no estaba matriculado
    public boolean anularMatricula(Long idAlumno, Long idCurso) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Alumno a = buscarAlumno(em, idAlumno);
            Curso c = buscarCurso(em, idCurso);
            if (!c.getAlumnos().contains(a)) { // no estaba en el curso
                tx.rollback();
                return false;
            }
            c.removeAlumno(a); // delete en curso_alumno al hacer commit
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 6 y 11, null si no existe
    public Curso consultarCurso(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Curso c = em.find(Curso.class, id); // el profesor viene con el curso
            if (c != null) {
                c.getAlumnos().size(); // cargo la lista antes de cerrar, si no da error luego
            }
            return c;
        } finally {
            em.close();
        }
    }

    // opcion 7 y 9, null si no existe
    public Profesor consultarProfesor(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Profesor p = em.find(Profesor.class, id);
            if (p != null) {
                for (Curso c : p.getCursos()) { // cargo sus cursos
                    c.getAlumnos().size(); // y los alumnos de cada uno para poder contarlos
                }
            }
            return p;
        } finally {
            em.close();
        }
    }

    // opcion 8, 10 y 12, null si no existe
    public Alumno consultarAlumno(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Alumno a = em.find(Alumno.class, id); // el carnet viene con el alumno
            if (a != null) {
                a.getCursos().size(); // cargo sus cursos antes de cerrar
            }
            return a;
        } finally {
            em.close();
        }
    }

    // opcion 9, devuelve el profesor que tenia antes
    public Profesor cambiarProfesor(Long idCurso, Long idProfesor) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Curso c = buscarCurso(em, idCurso);
            Profesor nuevo = em.find(Profesor.class, idProfesor);
            if (nuevo == null) {
                throw new IllegalArgumentException("No existe ningún profesor con id " + idProfesor);
            }
            Profesor anterior = c.getProfesor();
            if (anterior != null) {
                anterior.removeCurso(c); // lo quito de la lista del anterior
            }
            nuevo.addCurso(c); // y lo pongo en la del nuevo, cambia profesor_id
            tx.commit(); // update de cursos
            return anterior;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 10, devuelve el numero anterior
    public String cambiarCarnet(Long idAlumno, String numeroNuevo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Alumno a = buscarAlumno(em, idAlumno);
            Carnet carnet = a.getCarnet();
            String anterior = carnet.getNumero();
            carnet.setNumero(numeroNuevo); // el carnet es managed, se guarda solo
            tx.commit(); // update, si el numero ya existe falla aqui
            return anterior;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            if (esDuplicado(e)) {
                throw new IllegalArgumentException("Ya existe un carnet con el número " + numeroNuevo);
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 11
    public void eliminarCurso(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Curso c = buscarCurso(em, id);
            em.remove(c); // borra sus filas de curso_alumno y el curso, los alumnos no
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // opcion 12, antes AcademiaApp comprueba que no tenga cursos
    public void eliminarAlumno(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Alumno a = buscarAlumno(em, id);
            em.remove(a); // por el cascade tambien se borra su carnet
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // auxiliares

    // alumno con su carnet, la fecha es la de hoy
    private Alumno nuevoAlumno(String nombre, String apellidos, String email, String numeroCarnet) {
        Alumno a = new Alumno(nombre, apellidos, email);
        a.setCarnet(new Carnet(numeroCarnet, LocalDate.now())); // los dos lados
        return a;
    }

    // find que lanza un error si no esta
    private Alumno buscarAlumno(EntityManager em, Long id) {
        Alumno a = em.find(Alumno.class, id);
        if (a == null) {
            throw new IllegalArgumentException("No existe ningún alumno con id " + id);
        }
        return a;
    }

    private Curso buscarCurso(EntityManager em, Long id) {
        Curso c = em.find(Curso.class, id);
        if (c == null) {
            throw new IllegalArgumentException("No existe ningún curso con id " + id);
        }
        return c;
    }

    // miro si el error viene de un unique, recorro las causas del error
    private boolean esDuplicado(Throwable e) {
        while (e != null) {
            if (e instanceof SQLIntegrityConstraintViolationException) {
                return true;
            }
            e = e.getCause();
        }
        return false;
    }
}