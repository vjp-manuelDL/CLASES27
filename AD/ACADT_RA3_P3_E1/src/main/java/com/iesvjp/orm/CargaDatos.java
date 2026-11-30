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

    // ids de los empleados para buscarlos en el paso 2
    private static Long idSanchez;
    private static Long idArroyo;
    private static Long idSala;
    private static Long idJimenez;

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING); // quito los mensajes de info

        try {
            guardarDatos();
            mostrarEmpleados();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            JPAUtil.cerrar(); // la factoria se cierra una vez al final
        }
    }

    // 1. primero los departamentos y despues los empleados con su departamento
    private static void guardarDatos() {
        System.out.println("1. Guardar departamentos y empleados");
        Departamento contabilidad = new Departamento("Contabilidad", "Sevilla");
        Departamento investigacion = new Departamento("Investigación", "Madrid");

        Empleado sanchez = new Empleado("Sánchez", "Empleado", 1040.0);
        Empleado arroyo = new Empleado("Arroyo", "Vendedor", 1500.0);
        Empleado sala = new Empleado("Sala", "Vendedor", 1625.0);
        Empleado jimenez = new Empleado("Jiménez", "Director", 2900.0);

        // le pongo a cada empleado su departamento
        sanchez.setDepartamento(contabilidad);
        arroyo.setDepartamento(contabilidad);
        sala.setDepartamento(contabilidad);
        jimenez.setDepartamento(investigacion);

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(contabilidad); // primero el lado uno, para que tenga id
            em.persist(investigacion);
            em.persist(sanchez); // insert con departamento_id = id de contabilidad
            em.persist(arroyo);
            em.persist(sala);
            em.persist(jimenez);
            tx.commit();

            idSanchez = sanchez.getId(); // me guardo los ids
            idArroyo = arroyo.getId();
            idSala = sala.getId();
            idJimenez = jimenez.getId();
            System.out.println("Guardados los empleados " + idSanchez + ", " + idArroyo + ", " + idSala + " y " + idJimenez);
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

    // 2. en un em nuevo busco cada empleado y saco su departamento
    private static void mostrarEmpleados() {
        System.out.println("\n2. Recuperar los empleados");
        EntityManager em = JPAUtil.getEntityManager(); // em nuevo, no tiene nada en memoria
        try {
            mostrar(em, idSanchez);
            mostrar(em, idArroyo);
            mostrar(em, idSala);
            mostrar(em, idJimenez);
        } finally {
            em.close();
        }
    }

    // muestro un empleado con los datos de su departamento
    private static void mostrar(EntityManager em, Long id) {
        Empleado e = em.find(Empleado.class, id); // select del empleado (y de su departamento)
        Departamento d = e.getDepartamento(); // llego al departamento desde el empleado
        System.out.println(e.getApellido() + " - " + e.getOficio() + " - " + d.getNombre() + " (" + d.getLocalidad() + ")");
    }
}
