package cl.estadiasur.estadiasur.model;

import cl.estadiasur.estadiasur.exception.ValidacionException;

public class Anfitrion {
    private final String rut;
    private String nombre;
    private String telefono;

    public Anfitrion(String rut, String nombre, String telefono) throws ValidacionException {
        if (rut == null || !rut.matches("^\\d{7,8}-[\\dkK]$")) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9.");
        }
        this.rut = rut;
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del anfitrión no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.matches("^\\d{9}$")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}

