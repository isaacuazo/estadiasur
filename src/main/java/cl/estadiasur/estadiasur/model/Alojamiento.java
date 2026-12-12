package cl.estadiasur.estadiasur.model;

import cl.estadiasur.estadiasur.exception.ValidacionException;

public abstract class Alojamiento implements VerificableReserva {
    private final String codigo;
    private String titulo;
    private int noches;
    private int tarifaBase;
    private Estado estado;
    private Anfitrion anfitrion;

    public Alojamiento(String codigo, String titulo, int noches, int tarifaBase,
                       Anfitrion anfitrion) throws ValidacionException {
        this(codigo, titulo, noches, tarifaBase, anfitrion, Estado.DISPONIBLE);
    }

    public Alojamiento(String codigo, String titulo, int noches, int tarifaBase,
                       Anfitrion anfitrion, Estado estado) throws ValidacionException {
        if (codigo == null || !codigo.matches("^ALJ-\\d{3}[A-Z]$")) {
            throw new ValidacionException("El código debe tener el formato ALJ-101A (ALJ-, 3 dígitos y 1 letra mayúscula).");
        }
        this.codigo = codigo;
        setTitulo(titulo);
        setNoches(noches);
        setTarifaBase(tarifaBase);
        setAnfitrion(anfitrion);
        this.estado = estado;
    }

    public abstract int calcularCostoTotal();
    public abstract String getTipo();

    public void avanzarEstado() throws ValidacionException {
        if (estado.esUltimo()) {
            throw new ValidacionException("El alojamiento ya está en el último estado.");
        }
        if (!cumpleCondicionesMinimas()) {
            throw new ValidacionException("No cumple las condiciones mínimas para avanzar de estado.");
        }
        estado = estado.siguiente();
    }

    protected int costoBase() {
        return noches * tarifaBase;
    }

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public int getNoches() { return noches; }
    public int getTarifaBase() { return tarifaBase; }
    public Estado getEstado() { return estado; }
    public Anfitrion getAnfitrion() { return anfitrion; }

    public void setTitulo(String titulo) throws ValidacionException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ValidacionException("El título o sector no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public void setNoches(int noches) throws ValidacionException {
        if (noches < 1 || noches > 60) {
            throw new ValidacionException("La cantidad de noches debe estar entre 1 y 60.");
        }
        this.noches = noches;
    }

    public void setTarifaBase(int tarifaBase) throws ValidacionException {
        if (tarifaBase <= 0) {
            throw new ValidacionException("La tarifa base por noche debe ser mayor a 0.");
        }
        this.tarifaBase = tarifaBase;
    }

    public void setAnfitrion(Anfitrion anfitrion) throws ValidacionException {
        if (anfitrion == null) {
            throw new ValidacionException("Debe asociar un anfitrión al alojamiento.");
        }
        this.anfitrion = anfitrion;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}
