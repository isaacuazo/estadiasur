package cl.estadiasur.estadiasur.dao;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.model.Anfitrion;

import java.util.List;
import java.util.Optional;

public interface AnfitrionDAO {
    void insertar(Anfitrion anfitrion) throws PersistenciaException;
    void actualizar(Anfitrion anfitrion) throws PersistenciaException;
    Optional<Anfitrion> buscarPorRut(String rut) throws PersistenciaException;
    List<Anfitrion> listar() throws PersistenciaException;
}