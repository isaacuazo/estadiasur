package cl.estadiasur.estadiasur.dao;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.exception.ValidacionException;
import cl.estadiasur.estadiasur.model.Anfitrion;
import cl.estadiasur.estadiasur.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnfitrionMySQLDAO implements AnfitrionDAO {

    private static final String SQL_INSERT =
            "INSERT INTO anfitrion (rut, nombre, telefono) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE anfitrion SET nombre = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_SELECT =
            "SELECT rut, nombre, telefono FROM anfitrion";

    @Override
    public void insertar(Anfitrion anfitrion) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, anfitrion.getRut());
            ps.setString(2, anfitrion.getNombre());
            ps.setString(3, anfitrion.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un anfitrión con el RUT " + anfitrion.getRut() + ".", e);
            }
            throw new PersistenciaException("No se pudo registrar el anfitrión.", e);
        }
    }

    @Override
    public void actualizar(Anfitrion anfitrion) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, anfitrion.getNombre());
            ps.setString(2, anfitrion.getTelefono());
            ps.setString(3, anfitrion.getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un anfitrión con el RUT " + anfitrion.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el anfitrión.", e);
        }
    }

    @Override
    public Optional<Anfitrion> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el anfitrión.", e);
        }
    }

    @Override
    public List<Anfitrion> listar() throws PersistenciaException {
        List<Anfitrion> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar los anfitriones.", e);
        }
        return lista;
    }

    // Mapeo: convierte la fila actual del ResultSet en un objeto Anfitrion
    private Anfitrion mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            return new Anfitrion(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        } catch (ValidacionException e) {
            throw new PersistenciaException("Dato inconsistente en la base de datos (anfitrión).", e);
        }
    }
}