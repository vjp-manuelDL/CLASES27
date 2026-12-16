package com.iesvjp.orm;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.iesvjp.orm.modelo.Departamento;
import com.iesvjp.orm.modelo.Empleado;
import com.iesvjp.orm.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class LaboratorioAsociaciones {

    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING); // quito los mensajes de info

        try {
            paso1SoloLadoInverso();
            paso2LosDosLados();
            paso3QuitarEmpleado();
            paso4EliminarDepartamento();
            paso5EntidadSinGuardar();
            paso6ColeccionConEmCerrado();
            paso7ColumnaDosVeces();
        } catch (RuntimeException e) {
            System.out.println("Error inesperado: " + e.getMessage());
        } finally {
            JPAUtil.cerrar(); // la factoria se cierra una vez al final
        }
    }

    // 1. solo añado a la lista, sin poner el departamento al empleado
    private static void paso1SoloLadoInverso() {
        System.out.println("Solo el lado inverso");
        Departamento d = new Departamento("Ventas", "Barcelona");
        Empleado e = new Empleado("López", "Vendedor", 1300.0);
        d.getEmpleados().add(e); // solo la lista, e.departamento sigue a null

        guardar(d); // el cascade guarda tambien al empleado
        // en mysql: select * from empleados -> departamento_id es NULL
        System.out.println("departamento_id del empleado " + e.getId() + ": " + idDepartamentoEnBd(e.getId()));
    }

    // 2. igual pero con addEmpleado
    private static void paso2LosDosLados() {
        System.out.println("Los dos lados");
        Departamento d = new Departamento("Marketing", "Valencia");
        Empleado e = new Empleado("Gil", "Comercial", 1400.0);
        d.addEmpleado(e); // lista + e.setDepartamento(d)

        guardar(d);
        System.out.println("departamento_id del empleado " + e.getId() + ": " + idDepartamentoEnBd(e.getId()));
    }

    // 3. quito un empleado de un departamento con dos
    // para la segunda parte pon orphanRemoval = false en Departamento, ejecuta y vuelve a ponerlo a true
    private static void paso3QuitarEmpleado() {
        System.out.println("Quitar un empleado");
        Departamento d = new Departamento("Compras", "Bilbao");
        Empleado e1 = new Empleado("Ruiz", "Comprador", 1350.0);
        Empleado e2 = new Empleado("Mora", "Comprador", 1350.0);
        d.addEmpleado(e1);
        d.addEmpleado(e2);
        guardar(d);

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Departamento dep = em.find(Departamento.class, d.getId()); // managed
            Empleado quitar = em.find(Empleado.class, e1.getId()); // el que voy a quitar
            dep.removeEmpleado(quitar); // lo saco de la lista y le quito el departamento
            System.out.println("Quito a " + quitar.getApellido() + " y hago commit:");
            tx.commit(); // con orphanRemoval true -> delete, con false -> update departamento_id = null
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error, se hace rollback: " + ex.getMessage());
        } finally {
            em.close();
        }
        System.out.println("¿Sigue " + e1.getApellido() + " en la tabla empleados? " + (buscarEmpleado(e1.getId()) != null));
    }

    // 4. borro un departamento que tiene empleados
    private static void paso4EliminarDepartamento() {
        System.out.println(" Eliminar un departamento");
        Departamento d = new Departamento("Logística", "Zaragoza");
        Empleado e1 = new Empleado("Díaz", "Mozo", 1100.0);
        Empleado e2 = new Empleado("Vega", "Mozo", 1100.0);
        d.addEmpleado(e1);
        d.addEmpleado(e2);
        guardar(d);

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Departamento dep = em.find(Departamento.class, d.getId()); // remove necesita un objeto
            em.remove(dep); // por el cascade tambien se borran sus empleados
            System.out.println("Borro el departamento y hago commit:");
            tx.commit(); // delete de los empleados y despues del departamento
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error, se hace rollback: " + ex.getMessage());
        } finally {
            em.close();
        }
        boolean sigueDiaz = buscarEmpleado(e1.getId()) != null;
        boolean sigueVega = buscarEmpleado(e2.getId()) != null;
        System.out.println("Sigue Díaz en la tabla: " + sigueDiaz);
        System.out.println("Sigue Vega en la tabla: " + sigueVega);
    }

    // 5. guardo un empleado cuyo departamento no esta guardado
    private static void paso5EntidadSinGuardar() {
        System.out.println("Entidad sin guardar");
        Departamento d = new Departamento("Calidad", "Sevilla"); // transient, no lo guardo
        Empleado e = new Empleado("Pérez", "Técnico", 1500.0);
        e.setDepartamento(d);

        // primero el error
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(e); // falla, su departamento no existe en la bd
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error: " + ex.getMessage());
        } finally {
            em.close();
        }

        // corregido: guardo antes el departamento
        Departamento d2 = new Departamento("Calidad", "Sevilla");
        Empleado e2 = new Empleado("Pérez", "Técnico", 1500.0);
        e2.setDepartamento(d2);
        em = JPAUtil.getEntityManager();
        tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(d2); // primero el lado uno
            em.persist(e2); // ahora si tiene a donde apuntar
            tx.commit();
            System.out.println("Corregido: empleado " + e2.getId() + " guardado en el departamento " + d2.getId());
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error: " + ex.getMessage());
        } finally {
            em.close();
        }
    }

    // 6. uso la lista despues de cerrar el em
    private static void paso6ColeccionConEmCerrado() {
        System.out.println("Coleccion con el EntityManager cerrado");
        Departamento nuevo = new Departamento("Soporte", "Málaga");
        nuevo.addEmpleado(new Empleado("Ramos", "Técnico", 1450.0));
        nuevo.addEmpleado(new Empleado("Núñez", "Técnico", 1450.0));
        guardar(nuevo);

        // primero el error
        EntityManager em = JPAUtil.getEntityManager();
        Departamento d = em.find(Departamento.class, nuevo.getId()); // la lista todavia no se carga
        em.close(); // d pasa a detached con la lista sin cargar
        try {
            System.out.println("Empleados: " + d.getEmpleados().size()); // falla, ya no puede ir a la bd
        } catch (RuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }

        // corregido: uso la lista antes de cerrar
        em = JPAUtil.getEntityManager();
        try {
            Departamento d2 = em.find(Departamento.class, nuevo.getId());
            int total = d2.getEmpleados().size(); // aqui hace la select de los empleados
            System.out.println("Corregido, empleados: " + total);
        } finally {
            em.close();
        }
    }

    // 7. leo idDepartamento, la columna mapeada dos veces
    private static void paso7ColumnaDosVeces() {
        System.out.println(" Columna mapeada dos veces");
        Departamento d = new Departamento("Legal", "Granada");
        Empleado e = new Empleado("Sanz", "Abogado", 2200.0);
        d.addEmpleado(e);
        guardar(d);

        Empleado bd = buscarEmpleado(e.getId()); // lo leo de la bd, en memoria idDepartamento sigue null
        System.out.println(bd.getApellido() + " : idDepartamento = " + bd.getIdDepartamento());
    }

    // auxiliares

    // guarda un departamento (y por el cascade sus empleados) en su propia transaccion
    private static void guardar(Departamento d) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(d);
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

    // busco un empleado en un em nuevo para ver lo que hay de verdad en la bd
    private static Empleado buscarEmpleado(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Empleado.class, id);
        } finally {
            em.close();
        }
    }

    // lo que hay en departamento_id para ese empleado
    private static Long idDepartamentoEnBd(Long idEmpleado) {
        Empleado e = buscarEmpleado(idEmpleado);
        return e.getIdDepartamento(); // null si no tiene departamento
    }
}
