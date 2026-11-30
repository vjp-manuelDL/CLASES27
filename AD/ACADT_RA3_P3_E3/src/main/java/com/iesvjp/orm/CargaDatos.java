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

    // ids para el paso 2
    private static Long idContabilidad;
    private static Long idInvestigacion;
    private static Long idJimenez;

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING); // quito los mensajes de info

        try {
            guardarDatos();
            mostrarDepartamentos();
            mostrarJimenez();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            JPAUtil.cerrar(); // la factoria se cierra una vez al final
        }
    }

    // 1. relaciono con addEmpleado (los dos lados) y guardo solo los departamentos
    private static void guardarDatos() {
        System.out.println("1. Guardar departamentos y empleados");
        Departamento contabilidad = new Departamento("Contabilidad", "Sevilla");
        Departamento investigacion = new Departamento("Investigación", "Madrid");

        Empleado jimenez = new Empleado("Jiménez", "Director", 2900.0); // lo guardo en una variable para sacar su id
        contabilidad.addEmpleado(new Empleado("Sánchez", "Empleado", 1040.0));
        contabilidad.addEmpleado(new Empleado("Arroyo", "Vendedor", 1500.0));
        contabilidad.addEmpleado(new Empleado("Sala", "Vendedor", 1625.0));
        investigacion.addEmpleado(jimenez);

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(contabilidad); // por el cascade tambien se guardan sus empleados
            em.persist(investigacion);
            tx.commit();

            idContabilidad = contabilidad.getId(); // me guardo los ids
            idInvestigacion = investigacion.getId();
            idJimenez = jimenez.getId();
            System.out.println("Guardados los departamentos " + idContabilidad + " y " + idInvestigacion
                    + ", Jiménez tiene el id " + idJimenez);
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

    // 2. desde el departamento llego a sus empleados
    private static void mostrarDepartamentos() {
        System.out.println("\n2. Recuperar los departamentos");
        EntityManager em = JPAUtil.getEntityManager(); // em nuevo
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
        for (Empleado e : d.getEmpleados()) { // select de los empleados con ese departamento_id
            System.out.println("   " + e.getApellido() + " - " + e.getOficio() + " - " + e.getSalario());
        }
    }

    // y desde el empleado llego a su departamento (por eso es bidireccional)
    private static void mostrarJimenez() {
        System.out.println("\nDepartamento de Jiménez");
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Empleado e = em.find(Empleado.class, idJimenez);
            System.out.println(e.getApellido() + " trabaja en " + e.getDepartamento().getNombre());
        } finally {
            em.close();
        }
    }
}
