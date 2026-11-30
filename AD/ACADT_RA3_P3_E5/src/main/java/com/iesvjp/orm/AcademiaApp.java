package com.iesvjp.orm;

import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.iesvjp.orm.modelo.Alumno;
import com.iesvjp.orm.modelo.Curso;
import com.iesvjp.orm.modelo.Profesor;
import com.iesvjp.orm.util.JPAUtil;

// menu y peticion de datos, la persistencia esta en GestorAcademia
public class AcademiaApp {

    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");
    private static final Scanner sc = new Scanner(System.in);
    private static final GestorAcademia gestor = new GestorAcademia();

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING); // quito los mensajes de info

        try {
            gestor.insertarEjemplos();
            System.out.println("Datos de ejemplo guardados: 2 profesores, 3 cursos y 4 alumnos");

            int opcion;
            do {
                mostrarMenu();
                opcion = leerEntero("Opción: ");
                try {
                    switch (opcion) {
                        case 1 -> altaProfesor();
                        case 2 -> altaCurso();
                        case 3 -> altaAlumno();
                        case 4 -> matricular();
                        case 5 -> anularMatricula();
                        case 6 -> consultarCurso();
                        case 7 -> consultarProfesor();
                        case 8 -> consultarAlumno();
                        case 9 -> cambiarProfesor();
                        case 10 -> cambiarCarnet();
                        case 11 -> eliminarCurso();
                        case 12 -> eliminarAlumno();
                        case 0 -> System.out.println("Saliendo...");
                        default -> System.out.println("Opción no válida");
                    }
                } catch (NoEncontradoException | DuplicadoException e) { // mis excepciones
                    System.out.println("ERROR: " + e.getMessage() + ". Operación deshecha.");
                } catch (RuntimeException e) { // cualquier otro fallo, sigo con el menu
                    System.out.println("ERROR en la base de datos: " + e.getMessage());
                }
            } while (opcion != 0);
        } catch (RuntimeException e) {
            System.out.println("No se ha podido arrancar: " + e.getMessage());
        } finally {
            JPAUtil.cerrar(); // opcion 0: cierro la factoria y termino
        }
    }

    // el titulo es el del enunciado
    private static void mostrarMenu() {
        System.out.println("\n===== GESTIÓN DE LA ACADEMIA =====");
        System.out.println(" 1. Alta de profesor");
        System.out.println(" 2. Alta de curso");
        System.out.println(" 3. Alta de alumno");
        System.out.println(" 4. Matricular a un alumno en un curso");
        System.out.println(" 5. Anular una matrícula");
        System.out.println(" 6. Consultar curso");
        System.out.println(" 7. Consultar profesor");
        System.out.println(" 8. Consultar alumno");
        System.out.println(" 9. Cambiar el profesor de un curso");
        System.out.println("10. Cambiar el número de carnet de un alumno");
        System.out.println("11. Eliminar un curso");
        System.out.println("12. Eliminar un alumno");
        System.out.println(" 0. Salir");
    }

    // 1
    private static void altaProfesor() {
        String nombre = leerTexto("Nombre: ", 60);
        String especialidad = leerTexto("Especialidad: ", 40);
        Long id = gestor.altaProfesor(nombre, especialidad);
        System.out.println("Profesor guardado con id " + id);
    }

    // 2
    private static void altaCurso() {
        String nombre = leerTexto("Nombre del curso: ", 60);
        Integer horas = leerHoras();
        Long idProfesor = leerLong("Id del profesor: ");
        Long id = gestor.altaCurso(nombre, horas, idProfesor); // si el profesor no existe salta NoEncontradoException
        System.out.println("Curso guardado con id " + id);
    }

    // 3
    private static void altaAlumno() {
        String nombre = leerTexto("Nombre: ", 40);
        String apellidos = leerTexto("Apellidos: ", 80);
        String email = leerTexto("Email: ", 100);
        String numero = leerNumeroCarnet();
        Long id = gestor.altaAlumno(nombre, apellidos, email, numero);
        System.out.println("Alumno guardado con id " + id + " (con su carnet " + numero + ")");
    }

    // 4
    private static void matricular() {
        Long idAlumno = leerLong("Id del alumno: ");
        Long idCurso = leerLong("Id del curso: ");
        if (gestor.matricular(idAlumno, idCurso)) {
            System.out.println("Alumno " + idAlumno + " matriculado en el curso " + idCurso);
        } else {
            System.out.println("El alumno ya estaba matriculado en ese curso");
        }
    }

    // 5
    private static void anularMatricula() {
        Long idAlumno = leerLong("Id del alumno: ");
        Long idCurso = leerLong("Id del curso: ");
        if (gestor.anularMatricula(idAlumno, idCurso)) {
            System.out.println("Matrícula anulada");
        } else {
            System.out.println("El alumno no estaba matriculado en ese curso");
        }
    }

    // 6
    private static void consultarCurso() {
        Long id = leerLong("Id del curso: ");
        Curso c = gestor.consultarCurso(id);
        if (c == null) {
            System.out.println("No existe ningún curso con id " + id);
            return;
        }
        System.out.println(c.getNombre() + " (" + c.getHoras() + " horas)");
        System.out.println("Profesor: " + (c.getProfesor() != null ? c.getProfesor().getNombre() : "sin profesor"));
        System.out.println("Alumnos matriculados: " + c.getAlumnos().size());
        for (Alumno a : c.getAlumnos()) { // la lista ya viene cargada del gestor
            System.out.println("   " + a.getId() + " - " + a.getNombre() + " " + a.getApellidos());
        }
    }

    // 7
    private static void consultarProfesor() {
        Long id = leerLong("Id del profesor: ");
        Profesor p = gestor.consultarProfesor(id);
        if (p == null) {
            System.out.println("No existe ningún profesor con id " + id);
            return;
        }
        System.out.println(p.getNombre() + " - " + p.getEspecialidad());
        System.out.println("Cursos: " + p.getCursos().size());
        for (Curso c : p.getCursos()) {
            System.out.println("   " + c.getId() + " - " + c.getNombre() + ": " + c.getAlumnos().size() + " alumnos");
        }
    }

    // 8
    private static void consultarAlumno() {
        Long id = leerLong("Id del alumno: ");
        Alumno a = gestor.consultarAlumno(id);
        if (a == null) {
            System.out.println("No existe ningún alumno con id " + id);
            return;
        }
        System.out.println(a.getNombre() + " " + a.getApellidos() + " - " + a.getEmail());
        System.out.println("Carnet: " + a.getCarnet().getNumero() + ", expedido el " + a.getCarnet().getFechaExpedicion());
        System.out.println("Cursos: " + a.getCursos().size());
        for (Curso c : a.getCursos()) {
            System.out.println("   " + c.getId() + " - " + c.getNombre());
        }
    }

    // 9
    private static void cambiarProfesor() {
        Long idCurso = leerLong("Id del curso: ");
        Long idProfesor = leerLong("Id del nuevo profesor: ");
        Profesor anterior = gestor.cambiarProfesor(idCurso, idProfesor);
        Profesor nuevo = gestor.consultarProfesor(idProfesor); // para mostrar su nombre
        System.out.println("Profesor anterior: " + (anterior != null ? anterior.getNombre() : "sin profesor"));
        System.out.println("Profesor nuevo: " + nuevo.getNombre());
    }

    // 10
    private static void cambiarCarnet() {
        Long idAlumno = leerLong("Id del alumno: ");
        String numero = leerNumeroCarnet();
        String anterior = gestor.cambiarCarnet(idAlumno, numero);
        System.out.println("Número anterior: " + anterior);
        System.out.println("Número nuevo: " + numero);
    }

    // 11
    private static void eliminarCurso() {
        Long id = leerLong("Id del curso: ");
        Curso c = gestor.consultarCurso(id);
        if (c == null) {
            System.out.println("No existe ningún curso con id " + id);
            return;
        }
        System.out.println(c.getNombre() + " tiene " + c.getAlumnos().size() + " alumnos matriculados");
        if (leerSN("¿Seguro que quieres eliminarlo? (S/N): ")) {
            gestor.eliminarCurso(id);
            System.out.println("Curso " + id + " eliminado");
        } else {
            System.out.println("Operación cancelada");
        }
    }

    // 12
    private static void eliminarAlumno() {
        Long id = leerLong("Id del alumno: ");
        Alumno a = gestor.consultarAlumno(id);
        if (a == null) {
            System.out.println("No existe ningún alumno con id " + id);
            return;
        }
        int cursos = a.getCursos().size();
        if (cursos > 0) { // si esta matriculado no lo borro
            System.out.println("No se puede eliminar: está matriculado en " + cursos + " curso(s)");
            return;
        }
        if (leerSN("¿Seguro que quieres eliminar a " + a.getNombre() + " " + a.getApellidos() + "? (S/N): ")) {
            gestor.eliminarAlumno(id);
            System.out.println("Alumno " + id + " eliminado junto con su carnet");
        } else {
            System.out.println("Operación cancelada");
        }
    }

    // lectura de datos, si esta mal vuelvo a pedir

    // texto obligatorio con maximo de caracteres
    private static String leerTexto(String msg, int max) {
        while (true) {
            System.out.print(msg);
            String txt = sc.nextLine().trim();
            if (txt.isEmpty()) {
                System.out.println("Este campo es obligatorio");
            } else if (txt.length() > max) {
                System.out.println("Máximo " + max + " caracteres");
            } else {
                return txt;
            }
        }
    }

    // el numero de carnet tiene que tener 10 caracteres justos
    private static String leerNumeroCarnet() {
        while (true) {
            System.out.print("Número de carnet (10 caracteres): ");
            String txt = sc.nextLine().trim().toUpperCase();
            if (txt.length() == 10) {
                return txt;
            }
            System.out.println("Tiene que tener 10 caracteres");
        }
    }

    // horas, como minimo 1
    private static Integer leerHoras() {
        while (true) {
            int n = leerEntero("Horas: ");
            if (n >= 1) {
                return n;
            }
            System.out.println("Tiene que tener al menos 1 hora");
        }
    }

    private static int leerEntero(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) { // si escribe letras
                System.out.println("Tienes que escribir un número entero");
            }
        }
    }

    private static Long leerLong(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                long n = Long.parseLong(sc.nextLine().trim());
                if (n > 0) {
                    return n;
                }
                System.out.println("El id tiene que ser mayor que 0");
            } catch (NumberFormatException e) {
                System.out.println("Tienes que escribir un número");
            }
        }
    }

    // solo acepto S o N
    private static boolean leerSN(String msg) {
        while (true) {
            System.out.print(msg);
            String txt = sc.nextLine().trim().toUpperCase();
            if (txt.equals("S")) {
                return true;
            }
            if (txt.equals("N")) {
                return false;
            }
            System.out.println("Escribe S o N");
        }
    }
}
