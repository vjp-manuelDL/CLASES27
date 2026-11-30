package com.iesvjp.orm;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.iesvjp.orm.modelo.Departamento;
import com.iesvjp.orm.modelo.Empleado;
import com.iesvjp.orm.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class CargaDatos {

    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    // ids de los departamentos para buscarlos en el paso 2
    private static Long idContabilidad;
    private static Long idInvestigacion;

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING); // quito los mensajes de info

        try {
            guardarDatos();
            mostrarDepartamentos();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            JPAUtil.cerrar(); // la factoria se cierra una vez al final
        }
    }

    // 1. meto los empleados en la lista y guardo solo los departamentos
    private static void guardarDatos() {
        System.out.println("1. Guardar departamentos y empleados");
        Departamento contabilidad = new Departamento("Contabilidad", "Sevilla");
        Departamento investigacion = new Departamento("Investigación", "Madrid");

        // añado cada empleado a la lista de su departamento
        contabilidad.getEmpleados().add(new Empleado("Sánchez", "Empleado", 1040.0));
        contabilidad.getEmpleados().add(new Empleado("Arroyo", "Vendedor", 1500.0));
        contabilidad.getEmpleados().add(new Empleado("Sala", "Vendedor", 1625.0));
        investigacion.getEmpleados().add(new Empleado("Jiménez", "Director", 2900.0));

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(contabilidad); // por el cascade tambien se guardan sus 3 empleados
            em.persist(investigacion); // y este su empleado
            tx.commit(); // aqui se rellenan las filas de departamento_empleados

            idContabilidad = contabilidad.getId(); // me guardo los ids
            idInvestigacion = investigacion.getId();
            System.out.println("Guardados los departamentos " + idContabilidad + " y " + idInvestigacion);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback(); // si falla deshago todo
                System.out.println("Error al guardar, se hace rollback");
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // 2. en un em nuevo busco cada departamento y recorro sus empleados
    private static void mostrarDepartamentos() {
        System.out.println("\n2. Recuperar los departamentos");
        EntityManager em = JPAUtil.getEntityManager(); // em nuevo, no tiene nada en memoria
        try {
            mostrar(em, idContabilidad);
            mostrar(em, idInvestigacion);
        } finally {
            em.close(); // lo cierro despues de recorrer las listas
        }
    }

    // muestro un departamento y todos sus empleados
    private static void mostrar(EntityManager em, Long id) {
        Departamento d = em.find(Departamento.class, id); // select del departamento
        System.out.println(d.getNombre() + " (" + d.getLocalidad() + ")");
        for (Empleado e : d.getEmpleados()) { // al usar la lista hace otra select con la tabla intermedia
            System.out.println("   " + e.getApellido() + " - " + e.getOficio() + " - " + e.getSalario());
        }
    }
}
