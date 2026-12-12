package cl.estadiasur.estadiasur.model;

import cl.estadiasur.estadiasur.exception.ValidacionException;

public class Cabana extends Alojamiento {
    private static final int RECARGO_POR_HUESPED_EXTRA = 5000;

    private int capacidad;
    private boolean terrazaQuincho;

    public Cabana(String codigo, String titulo, int noches, int tarifaBase, Anfitrion anfitrion,
                  int capacidad, boolean terrazaQuincho) throws ValidacionException {
        super(codigo, titulo, noches, tarifaBase, anfitrion);
        setCapacidad(capacidad);
        this.terrazaQuincho = terrazaQuincho;
    }

    public Cabana(String codigo, String titulo, int noches, int tarifaBase, Anfitrion anfitrion,
                  Estado estado, int capacidad, boolean terrazaQuincho) throws ValidacionException {
        super(codigo, titulo, noches, tarifaBase, anfitrion, estado);
        setCapacidad(capacidad);
        this.terrazaQuincho = terrazaQuincho;
    }

    public int getCapacidad() { return capacidad; }
    public boolean isTerrazaQuincho() { return terrazaQuincho; }
    public void setTerrazaQuincho(boolean terrazaQuincho) { this.terrazaQuincho = terrazaQuincho; }

    public void setCapacidad(int capacidad) throws ValidacionException {
        if (capacidad < 1 || capacidad > 12) {
            throw new ValidacionException("La capacidad de huéspedes debe estar entre 1 y 12.");
        }
        this.capacidad = capacidad;
    }

    @Override
    public int calcularCostoTotal() {
        int total = costoBase();
        if (capacidad > 4) {
            total += (capacidad - 4) * RECARGO_POR_HUESPED_EXTRA * getNoches();
        }
        return total;
    }

    @Override
    public String getTipo() { return "Cabaña/Casa"; }

    @Override
    public boolean cumpleCondicionesMinimas() {
        return capacidad >= 1 && getTarifaBase() > 0;
    }
}