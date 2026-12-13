package cl.estadiasur.estadiasur;

import cl.estadiasur.estadiasur.dao.*;
import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.model.*;

public class PruebaDAO {
    public static void main(String[] args) {
        AnfitrionDAO anfitrionDAO = new AnfitrionMySQLDAO();
        AlojamientoDAO alojamientoDAO = new AlojamientoMySQLDAO();
        try {
            Anfitrion ana = new Anfitrion("12345678-9", "Ana Pérez", "912345678");
            if (anfitrionDAO.buscarPorRut(ana.getRut()).isEmpty()) {
                anfitrionDAO.insertar(ana);
            }

            Cabana cabana = new Cabana("ALJ-101A", "Lago Ranco", 3, 40000, ana, 6, true);
            alojamientoDAO.insertar(cabana);
            System.out.println("Insertada. Total: " + alojamientoDAO.listarTodos().size());

            for (Alojamiento a : alojamientoDAO.listarTodos()) {
                System.out.println(a.getCodigo() + " " + a.getTipo() + " "
                        + a.getEstado() + " $" + a.calcularCostoTotal());
            }

            alojamientoDAO.actualizarEstado("ALJ-101A", Estado.RESERVADO);
            System.out.println("Estado ahora: "
                    + alojamientoDAO.buscarPorCodigo("ALJ-101A").get().getEstado());

            System.out.println("Por anfitrión: " + alojamientoDAO.contarPorAnfitrion(ana.getRut()));
            System.out.println("Cabañas activas: "
                    + alojamientoDAO.contarActivosPorTipo(AlojamientoDAO.TIPO_CABANA));

            // Error esperado 1: código repetido
            try {
                alojamientoDAO.insertar(cabana);
            } catch (PersistenciaException e) {
                System.out.println("Esperado -> " + e.getMessage());
            }

            // Error esperado 2: anfitrión que no existe en la base
            try {
                Anfitrion fantasma = new Anfitrion("98765432-1", "No Existe", "900000000");
                alojamientoDAO.insertar(new Departamento("ALJ-204B", "Centro", 2, 30000, fantasma, 8, true));
            } catch (PersistenciaException e) {
                System.out.println("Esperado -> " + e.getMessage());
            }

            alojamientoDAO.eliminar("ALJ-101A");
            System.out.println("Después de eliminar: " + alojamientoDAO.listarTodos().size());

        } catch (Exception e) {
            System.out.println("Error inesperado: " + e);
            if (e.getCause() != null) {
                System.out.println("Causa: " + e.getCause().getMessage());
            }
        }
    }
}