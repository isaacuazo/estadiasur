package cl.estadiasur.estadiasur.repository;

import cl.estadiasur.estadiasur.dao.AlojamientoDAO;
import cl.estadiasur.estadiasur.dao.AlojamientoMySQLDAO;
import cl.estadiasur.estadiasur.dao.AnfitrionDAO;
import cl.estadiasur.estadiasur.dao.AnfitrionMySQLDAO;
import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.exception.ReglaNegocioException;
import cl.estadiasur.estadiasur.exception.ValidacionException;
import cl.estadiasur.estadiasur.model.Alojamiento;
import cl.estadiasur.estadiasur.model.Anfitrion;
import cl.estadiasur.estadiasur.model.Cabana;
import cl.estadiasur.estadiasur.model.Estado;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AlojamientoRepository {
    public static final int MAX_POR_ANFITRION = 3;   // R2
    public static final int MAX_POR_TIPO = 5;        // R3

    private final AlojamientoDAO alojamientoDAO;
    private final AnfitrionDAO anfitrionDAO;
    private final List<Alojamiento> cache = new ArrayList<>();

    public AlojamientoRepository() {
        this(new AlojamientoMySQLDAO(), new AnfitrionMySQLDAO());
    }

    public AlojamientoRepository(AlojamientoDAO alojamientoDAO, AnfitrionDAO anfitrionDAO) {
        this.alojamientoDAO = alojamientoDAO;
        this.anfitrionDAO = anfitrionDAO;
    }

    // ---------- Colección en memoria ----------
    public void recargar() throws PersistenciaException {
        List<Alojamiento> desdeBD = alojamientoDAO.listarTodos();
        cache.clear();
        cache.addAll(desdeBD);
    }

    public List<Alojamiento> listar() {
        return List.copyOf(cache);
    }

    public List<Alojamiento> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listar();
        }
        String criterio = texto.trim().toLowerCase();
        return cache.stream()
                .filter(a -> a.getCodigo().toLowerCase().contains(criterio)
                        || a.getAnfitrion().getNombre().toLowerCase().contains(criterio)
                        || a.getAnfitrion().getRut().toLowerCase().contains(criterio))
                .collect(Collectors.toList());
    }

    public Optional<Alojamiento> buscarPorCodigo(String codigo) {
        return cache.stream()
                .filter(a -> a.getCodigo().equals(codigo))
                .findFirst();
    }

    public List<Anfitrion> listarAnfitriones() throws PersistenciaException {
        return anfitrionDAO.listar();
    }

    // ---------- Operaciones con reglas de negocio ----------
    public void registrar(Alojamiento a) throws ReglaNegocioException, PersistenciaException {
        a.setEstado(Estado.DISPONIBLE);                       // C6: siempre parte en el primer estado
        validarLimiteAnfitrion(a.getAnfitrion().getRut());    // R2
        validarCapacidadTipo(a);                              // R3
        asegurarAnfitrion(a.getAnfitrion());
        alojamientoDAO.insertar(a);
        recargar();
    }

    public void actualizar(Alojamiento nuevo) throws ReglaNegocioException, PersistenciaException {
        Alojamiento original = alojamientoDAO.buscarPorCodigo(nuevo.getCodigo())
                .orElseThrow(() -> new ReglaNegocioException(
                        "No existe un alojamiento con el código " + nuevo.getCodigo() + "."));

        if (original.getClass() != nuevo.getClass()) {
            throw new ReglaNegocioException("No se puede cambiar el tipo de un alojamiento ya registrado.");
        }
        String rutNuevo = nuevo.getAnfitrion().getRut();
        if (!rutNuevo.equals(original.getAnfitrion().getRut())) {
            validarLimiteAnfitrion(rutNuevo);                 // R2 solo si cambia de anfitrión
        }
        asegurarAnfitrion(nuevo.getAnfitrion());
        nuevo.setEstado(original.getEstado());                // el estado solo cambia con avanzarEstado
        alojamientoDAO.actualizar(nuevo);
        recargar();
    }

    public void avanzarEstado(String codigo) throws ReglaNegocioException, PersistenciaException {
        Alojamiento a = alojamientoDAO.buscarPorCodigo(codigo)
                .orElseThrow(() -> new ReglaNegocioException(
                        "No existe un alojamiento con el código " + codigo + "."));
        try {
            a.avanzarEstado();                                // valida orden y condiciones mínimas
        } catch (ValidacionException e) {
            throw new ReglaNegocioException(e.getMessage());
        }
        alojamientoDAO.actualizarEstado(codigo, a.getEstado());
        recargar();
    }

    public void eliminar(String codigo) throws PersistenciaException {
        alojamientoDAO.eliminar(codigo);
        recargar();
    }

    // ---------- Reglas privadas ----------
    private void validarLimiteAnfitrion(String rut) throws ReglaNegocioException, PersistenciaException {
        if (alojamientoDAO.contarPorAnfitrion(rut) >= MAX_POR_ANFITRION) {
            throw new ReglaNegocioException("El anfitrión ya tiene " + MAX_POR_ANFITRION
                    + " alojamientos, que es el máximo permitido.");
        }
    }

    private void validarCapacidadTipo(Alojamiento a) throws ReglaNegocioException, PersistenciaException {
        String tipoBD = (a instanceof Cabana) ? AlojamientoDAO.TIPO_CABANA : AlojamientoDAO.TIPO_DEPARTAMENTO;
        if (alojamientoDAO.contarActivosPorTipo(tipoBD) >= MAX_POR_TIPO) {
            throw new ReglaNegocioException("Ya hay " + MAX_POR_TIPO + " alojamientos de tipo "
                    + a.getTipo() + " sin finalizar. Finalice alguno para registrar uno nuevo.");
        }
    }

    private void asegurarAnfitrion(Anfitrion anfitrion) throws PersistenciaException {
        if (anfitrionDAO.buscarPorRut(anfitrion.getRut()).isEmpty()) {
            anfitrionDAO.insertar(anfitrion);
        }
    }
}