package cl.estadiasur.estadiasur;

import cl.estadiasur.estadiasur.model.*;
import cl.estadiasur.estadiasur.repository.AlojamientoRepository;

public class PruebaRepository {
    private static final String[] CODIGOS = {
            "ALJ-101A", "ALJ-102A", "ALJ-103A", "ALJ-104A",
            "ALJ-105A", "ALJ-106A", "ALJ-107A", "ALJ-201B"};

    private interface Accion { void ejecutar() throws Exception; }

    private static void intentar(String etiqueta, Accion accion) {
        try {
            accion.ejecutar();
            System.out.println(etiqueta + " -> OK");
        } catch (Exception e) {
            System.out.println(etiqueta + " -> RECHAZADO: " + e.getMessage());
        }
    }

    private static void limpiar(AlojamientoRepository repo) {
        for (String c : CODIGOS) {
            try { repo.eliminar(c); } catch (Exception ignorada) { }
        }
    }

    public static void main(String[] args) {
        AlojamientoRepository repo = new AlojamientoRepository();
        try {
            limpiar(repo);
            Anfitrion h1 = new Anfitrion("11111111-1", "Ana Soto", "911111111");
            Anfitrion h2 = new Anfitrion("22222222-2", "Luis Mora", "922222222");
            Anfitrion h3 = new Anfitrion("33333333-3", "Rosa Vega", "933333333");

            for (String c : new String[]{"ALJ-101A", "ALJ-102A", "ALJ-103A"}) {
                repo.registrar(new Cabana(c, "Cabaña " + c, 2, 40000, h1, 6, true));
            }
            System.out.println("Registradas 3 cabañas de Ana. Total: " + repo.listar().size());

            intentar("4ta cabaña de Ana (R2)", () ->
                    repo.registrar(new Cabana("ALJ-104A", "Extra", 2, 40000, h1, 4, false)));

            repo.registrar(new Cabana("ALJ-105A", "Cabaña 105", 2, 40000, h2, 4, false));
            repo.registrar(new Cabana("ALJ-106A", "Cabaña 106", 2, 40000, h2, 4, false));
            System.out.println("Cabañas sin finalizar: 5");

            intentar("6ta cabaña activa (R3)", () ->
                    repo.registrar(new Cabana("ALJ-107A", "Cabaña 107", 2, 40000, h3, 4, false)));

            intentar("Departamento de Rosa", () ->
                    repo.registrar(new Departamento("ALJ-201B", "Centro", 3, 30000, h3, 8, true)));

            for (int i = 1; i <= 3; i++) {
                repo.avanzarEstado("ALJ-101A");
                System.out.println("101A ahora: " + repo.buscarPorCodigo("ALJ-101A").get().getEstado());
            }
            intentar("Avanzar desde el último estado", () -> repo.avanzarEstado("ALJ-101A"));

            intentar("Cabaña 107 tras finalizar la 101A (R3 libera cupo)", () ->
                    repo.registrar(new Cabana("ALJ-107A", "Cabaña 107", 2, 40000, h3, 4, false)));

            System.out.println("Buscar 'ana': " + repo.buscar("ana").size() + " (esperado 3)");
            System.out.println("Buscar 'ALJ-20': " + repo.buscar("ALJ-20").size() + " (esperado 1)");

            repo.actualizar(new Cabana("ALJ-102A", "Cabaña renovada", 5, 55000, h1, 8, false));
            Alojamiento editada = repo.buscarPorCodigo("ALJ-102A").get();
            System.out.println("102A editada: " + editada.getTitulo() + " $"
                    + editada.calcularCostoTotal() + " estado " + editada.getEstado());

            limpiar(repo);
            System.out.println("Limpieza hecha. Total: " + repo.listar().size());
        } catch (Exception e) {
            System.out.println("Error inesperado: " + e);
            if (e.getCause() != null) {
                System.out.println("Causa: " + e.getCause().getMessage());
            }
        }
    }
}