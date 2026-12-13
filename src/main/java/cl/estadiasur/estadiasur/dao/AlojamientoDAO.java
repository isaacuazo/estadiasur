package cl.estadiasur.estadiasur.dao;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.model.Alojamiento;
import cl.estadiasur.estadiasur.model.Estado;

import java.util.List;
import java.util.Optional;

public interface AlojamientoDAO {
    String TIPO_CABANA = "CABANA";
    String TIPO_DEPARTAMENTO = "DEPARTAMENTO";

    void insertar(Alojamiento alojamiento) throws PersistenciaException;
    void actualizar(Alojamiento alojamiento) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    void actualizarEstado(String codigo, Estado estado) throws PersistenciaException;
    Optional<Alojamiento> buscarPorCodigo(String codigo) throws PersistenciaException;
    List<Alojamiento> listarTodos() throws PersistenciaException;

    // Apoyo para las reglas R2 y R3 (las aplicará el Repository)
    int contarPorAnfitrion(String rut) throws PersistenciaException;
    int contarActivosPorTipo(String tipo) throws PersistenciaException;
}