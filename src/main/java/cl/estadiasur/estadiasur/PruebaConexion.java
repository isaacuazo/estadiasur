package cl.estadiasur.estadiasur;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.util.ConexionBD;

import java.sql.Connection;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection c = ConexionBD.obtenerConexion()) {
            System.out.println("Conexión OK: " + c.getCatalog());
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage() + " Causa: " + e.getCause().getMessage());
        } catch (Exception e) {
            System.out.println("Otro error: " + e);
        }
    }
}