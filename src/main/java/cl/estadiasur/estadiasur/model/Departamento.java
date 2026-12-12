package cl.estadiasur.estadiasur.model;

import cl.estadiasur.estadiasur.exception.ValidacionException;

public class Departamento extends Alojamiento {
    private static final int RECARGO_ESTACIONAMIENTO = 15000;

    private int piso;
    private boolean estacionamiento;

    public Departamento(String codigo, String titulo, int noches, int tarifaBase, Anfitrion anfitrion,
                        int piso, boolean estacionamiento) throws ValidacionException {
        super(codigo, titulo, noches, tarifaBase, anfitrion);
        setPiso(piso);
        this.estacionamiento = estacionamiento;
    }

    public Departamento(String codigo, String titulo, int noches, int tarifaBase, Anfitrion anfitrion,
                        Estado estado, int piso, boolean estacionamiento) throws ValidacionException {
        super(codigo, titulo, noches, tarifaBase, anfitrion, estado);
        setPiso(piso);
        this.estacionamiento = estacionamiento;
    }

    public int getPiso() { return piso; }
    public boolean isEstacionamiento() { return estacionamiento; }
    public void setEstacionamiento(boolean estacionamiento) { this.estacionamiento = estacionamiento; }

    public void setPiso(int piso) throws ValidacionException {
        if (piso < 1 || piso > 40) {
            throw new ValidacionException("El piso debe estar entre 1 y 40.");
        }
        this.piso = piso;
    }

    @Override
    public int calcularCostoTotal() {
        int total = costoBase();
        if (estacionamiento) {
            total += RECARGO_ESTACIONAMIENTO;
        }
        return total;
    }

    @Override
    public String getTipo() { return "Departamento"; }

    @Override
    public boolean cumpleCondicionesMinimas() {
        return piso >= 1 && getTarifaBase() > 0;
    }
}