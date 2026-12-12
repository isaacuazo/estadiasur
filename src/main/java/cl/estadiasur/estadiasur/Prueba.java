package cl.estadiasur.estadiasur;

import cl.estadiasur.estadiasur.exception.ValidacionException;
import cl.estadiasur.estadiasur.model.*;
import java.util.ArrayList;
import java.util.List;

public class Prueba {
    public static void main(String[] args) {
        try {
            Anfitrion a = new Anfitrion("12345678-9", "Ana Pérez", "912345678");
            List<Alojamiento> lista = new ArrayList<>();
            lista.add(new Cabana("ALJ-101A", "Lago Ranco", 3, 40000, a, 6, true));
            lista.add(new Departamento("ALJ-204B", "Centro", 2, 30000, a, 8, true));
            for (Alojamiento x : lista) {
                System.out.println(x.getCodigo() + " " + x.getTipo() + " $" + x.calcularCostoTotal());
            }
            new Cabana("XYZ-1", "Mal", 3, 40000, a, 6, true);
        } catch (ValidacionException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}