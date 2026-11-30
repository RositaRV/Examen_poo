package app;

import java.util.ArrayList;
import java.util.List;
import model.FocoLED;
import model.Organizador;
import model.Proyector;
import model.ReservaIluminacion;
import model.ValidacionException;

public class PruebaModelo {
    public static void main(String[] args) {
        Organizador aurora = new Organizador("ENT-0001", "Productora Aurora Eventos", "contacto@auroraeventos.cl");
        Organizador lumen = new Organizador("ENT-0002", "Centro Cultural Lumen", "reservas@lumen.cl");

        List<ReservaIluminacion> reservas = new ArrayList<>();
        reservas.add(new FocoLED("LUZ-0001", "Iluminación escenario principal", 2, aurora, 10, "Reforzado"));
        reservas.add(new Proyector("LUZ-0002", "Proyección de fondo para concierto", 3, lumen, "Full HD", "Trípode"));

        System.out.println("=== Resúmenes (polimorfismo con obtenerResumen y calcularValor) ===");
        int total = 0;
        for (ReservaIluminacion reserva : reservas) {
            System.out.println(reserva.obtenerResumen());
            total += reserva.calcularValor();
        }
        System.out.println("Total general: " + ReservaIluminacion.formatearPesos(total));

        System.out.println();
        System.out.println("=== Cálculos oficiales del enunciado ===");
        verificar("LUZ-0001", reservas.get(0).calcularValor(), 3000);
        verificar("LUZ-0002", reservas.get(1).calcularValor(), 12000);

        System.out.println();
        System.out.println("=== Avance de estados (base de la regla R1) ===");
        ReservaIluminacion primera = reservas.get(0);
        System.out.println("Estado inicial: " + primera.getEstado());
        primera.avanzarEstado();
        System.out.println("Después de avanzar: " + primera.getEstado());
        primera.avanzarEstado();
        System.out.println("Después de avanzar: " + primera.getEstado());
        try {
            primera.avanzarEstado();
            System.out.println("ERROR -> Avanzar desde Finalizada: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Avanzar desde Finalizada: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=== Validaciones (todas deben mostrar OK) ===");
        try {
            new FocoLED("LUZ-1", "Prueba", 1, aurora, 10, "Básico");
            System.out.println("ERROR -> Código mal formado: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Código mal formado: " + e.getMessage());
        }
        try {
            new FocoLED("LUZ-0009", "Prueba", 101, aurora, 10, "Básico");
            System.out.println("ERROR -> Jornadas fuera de rango: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Jornadas fuera de rango: " + e.getMessage());
        }
        try {
            new FocoLED("LUZ-0009", "Prueba", 1, aurora, 600, "Básico");
            System.out.println("ERROR -> Potencia fuera de rango: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Potencia fuera de rango: " + e.getMessage());
        }
        try {
            new FocoLED("LUZ-0009", "Prueba", 1, aurora, 10, "Colgante");
            System.out.println("ERROR -> Montaje inválido: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Montaje inválido: " + e.getMessage());
        }
        try {
            new Proyector("LUZ-0009", "   ", 1, lumen, "HD", "Mesa");
            System.out.println("ERROR -> Descripción vacía: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Descripción vacía: " + e.getMessage());
        }
        try {
            new Proyector("LUZ-0009", "Prueba", 1, lumen, "4K", "Mesa");
            System.out.println("ERROR -> Resolución inválida: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Resolución inválida: " + e.getMessage());
        }
        try {
            new Proyector("LUZ-0009", "Prueba", 1, null, "HD", "Mesa");
            System.out.println("ERROR -> Organizador nulo: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Organizador nulo: " + e.getMessage());
        }
        try {
            new Organizador("ORG-1", "Prueba", "a@b.cl");
            System.out.println("ERROR -> Código de organizador inválido: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Código de organizador inválido: " + e.getMessage());
        }
        try {
            new Organizador("ENT-0009", "Prueba", "correo-sin-arroba");
            System.out.println("ERROR -> Correo inválido: se esperaba un error");
        } catch (ValidacionException e) {
            System.out.println("OK -> Correo inválido: " + e.getMessage());
        }
    }

    private static void verificar(String codigo, int obtenido, int esperado) {
        String resultado = "ERROR";
        if (obtenido == esperado) {
            resultado = "OK";
        }
        System.out.println(resultado + " -> " + codigo + ": esperado "
                + ReservaIluminacion.formatearPesos(esperado) + ", obtenido "
                + ReservaIluminacion.formatearPesos(obtenido));
    }
}