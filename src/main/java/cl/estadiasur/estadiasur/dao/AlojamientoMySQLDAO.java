package cl.estadiasur.estadiasur.dao;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.exception.ValidacionException;
import cl.estadiasur.estadiasur.model.*;
import cl.estadiasur.estadiasur.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlojamientoMySQLDAO implements AlojamientoDAO {

    private static final String SQL_INSERT_BASE =
            "INSERT INTO alojamiento (codigo, tipo, titulo, noches, tarifa_base, estado, rut_anfitrion) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_CABANA =
            "INSERT INTO cabana (codigo, capacidad, terraza_quincho) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_DEPTO =
            "INSERT INTO departamento (codigo, piso, estacionamiento) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_BASE =
            "UPDATE alojamiento SET titulo = ?, noches = ?, tarifa_base = ?, estado = ?, rut_anfitrion = ? "
                    + "WHERE codigo = ?";
    private static final String SQL_UPDATE_CABANA =
            "UPDATE cabana SET capacidad = ?, terraza_quincho = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_DEPTO =
            "UPDATE departamento SET piso = ?, estacionamiento = ? WHERE codigo = ?";

    private static final String SQL_UPDATE_ESTADO =
            "UPDATE alojamiento SET estado = ? WHERE codigo = ?";
    private static final String SQL_DELETE =
            "DELETE FROM alojamiento WHERE codigo = ?";

    private static final String SQL_SELECT =
            "SELECT a.codigo, a.tipo, a.titulo, a.noches, a.tarifa_base, a.estado, "
                    + "h.rut, h.nombre, h.telefono, "
                    + "c.capacidad, c.terraza_quincho, "
                    + "d.piso, d.estacionamiento "
                    + "FROM alojamiento a "
                    + "JOIN anfitrion h ON h.rut = a.rut_anfitrion "
                    + "LEFT JOIN cabana c ON c.codigo = a.codigo "
                    + "LEFT JOIN departamento d ON d.codigo = a.codigo";

    private static final String SQL_COUNT_ANFITRION =
            "SELECT COUNT(*) FROM alojamiento WHERE rut_anfitrion = ?";
    private static final String SQL_COUNT_TIPO =
            "SELECT COUNT(*) FROM alojamiento WHERE tipo = ? AND estado <> 'FINALIZADO'";

    // ---------- INSERTAR (transacción) ----------
    @Override
    public void insertar(Alojamiento a) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_BASE)) {
                    ps.setString(1, a.getCodigo());
                    ps.setString(2, tipoBD(a));
                    ps.setString(3, a.getTitulo());
                    ps.setInt(4, a.getNoches());
                    ps.setInt(5, a.getTarifaBase());
                    ps.setString(6, a.getEstado().name());
                    ps.setString(7, a.getAnfitrion().getRut());
                    ps.executeUpdate();
                }
                insertarEspecifico(con, a);
                con.commit();
            } catch (SQLException e) {
                rollbackSilencioso(con);
                throw e;
            }
        } catch (SQLException e) {
            throw traducir("No se pudo registrar el alojamiento " + a.getCodigo() + ".", e);
        }
    }

    // ---------- ACTUALIZAR (transacción) ----------
    @Override
    public void actualizar(Alojamiento a) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_BASE)) {
                    ps.setString(1, a.getTitulo());
                    ps.setInt(2, a.getNoches());
                    ps.setInt(3, a.getTarifaBase());
                    ps.setString(4, a.getEstado().name());
                    ps.setString(5, a.getAnfitrion().getRut());
                    ps.setString(6, a.getCodigo());
                    if (ps.executeUpdate() == 0) {
                        // Al lanzar SQLException cae en el catch de abajo y se hace rollback
                        throw new SQLException("No existe un alojamiento con el código " + a.getCodigo());
                    }
                }
                actualizarEspecifico(con, a);
                con.commit();
            } catch (SQLException e) {
                rollbackSilencioso(con);
                throw e;
            }
        } catch (SQLException e) {
            throw traducir("No se pudo actualizar el alojamiento " + a.getCodigo() + ".", e);
        }
    }

    // ---------- ELIMINAR ----------
    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un alojamiento con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw traducir("No se pudo eliminar el alojamiento " + codigo + ".", e);
        }
    }

    // ---------- CAMBIAR ESTADO ----------
    @Override
    public void actualizarEstado(String codigo, Estado estado) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE_ESTADO)) {
            ps.setString(1, estado.name());
            ps.setString(2, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un alojamiento con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw traducir("No se pudo cambiar el estado de " + codigo + ".", e);
        }
    }

    // ---------- CONSULTAS ----------
    @Override
    public Optional<Alojamiento> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE a.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el alojamiento.", e);
        }
    }

    @Override
    public List<Alojamiento> listarTodos() throws PersistenciaException {
        List<Alojamiento> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " ORDER BY a.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar los alojamientos.", e);
        }
        return lista;
    }

    @Override
    public int contarPorAnfitrion(String rut) throws PersistenciaException {
        return contar(SQL_COUNT_ANFITRION, rut);
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws PersistenciaException {
        return contar(SQL_COUNT_TIPO, tipo);
    }

    // ---------- AUXILIARES ----------
    private int contar(String sql, String parametro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo realizar el conteo.", e);
        }
    }

    private String tipoBD(Alojamiento a) {
        return (a instanceof Cabana) ? TIPO_CABANA : TIPO_DEPARTAMENTO;
    }

    private void insertarEspecifico(Connection con, Alojamiento a) throws SQLException {
        if (a instanceof Cabana c) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_CABANA)) {
                ps.setString(1, c.getCodigo());
                ps.setInt(2, c.getCapacidad());
                ps.setBoolean(3, c.isTerrazaQuincho());
                ps.executeUpdate();
            }
        } else if (a instanceof Departamento d) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_DEPTO)) {
                ps.setString(1, d.getCodigo());
                ps.setInt(2, d.getPiso());
                ps.setBoolean(3, d.isEstacionamiento());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarEspecifico(Connection con, Alojamiento a) throws SQLException {
        if (a instanceof Cabana c) {
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_CABANA)) {
                ps.setInt(1, c.getCapacidad());
                ps.setBoolean(2, c.isTerrazaQuincho());
                ps.setString(3, c.getCodigo());
                ps.executeUpdate();
            }
        } else if (a instanceof Departamento d) {
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_DEPTO)) {
                ps.setInt(1, d.getPiso());
                ps.setBoolean(2, d.isEstacionamiento());
                ps.setString(3, d.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    // Mapeo: una fila del JOIN -> un objeto Cabana o Departamento
    private Alojamiento mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            Anfitrion anfitrion = new Anfitrion(
                    rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
            String codigo = rs.getString("codigo");
            String titulo = rs.getString("titulo");
            int noches = rs.getInt("noches");
            int tarifa = rs.getInt("tarifa_base");
            Estado estado = Estado.valueOf(rs.getString("estado"));

            if (TIPO_CABANA.equals(rs.getString("tipo"))) {
                return new Cabana(codigo, titulo, noches, tarifa, anfitrion, estado,
                        rs.getInt("capacidad"), rs.getBoolean("terraza_quincho"));
            }
            return new Departamento(codigo, titulo, noches, tarifa, anfitrion, estado,
                    rs.getInt("piso"), rs.getBoolean("estacionamiento"));
        } catch (ValidacionException | IllegalArgumentException e) {
            throw new PersistenciaException("Dato inconsistente en la base de datos (alojamiento).", e);
        }
    }

    private void rollbackSilencioso(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ex) {
            System.err.println("No se pudo hacer rollback: " + ex.getMessage());
        }
    }

    // Traduce códigos de error de MySQL/MariaDB a mensajes entendibles, conservando la causa
    private PersistenciaException traducir(String mensaje, SQLException e) {
        return switch (e.getErrorCode()) {
            case 1062 -> new PersistenciaException(mensaje + " Ya existe un alojamiento con ese código.", e);
            case 1452 -> new PersistenciaException(mensaje + " El anfitrión asociado no está registrado.", e);
            case 3819, 4025 -> new PersistenciaException(mensaje + " Un dato numérico está fuera de rango.", e);
            default -> new PersistenciaException(mensaje, e);
        };
    }
}