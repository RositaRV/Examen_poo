package app;

import dao.OrganizadorMySQLDAO;
import dao.PersistenciaException;
import dao.ReservaMySQLDAO;
import model.FocoLED;
import model.Organizador;
import model.Proyector;
import model.ReservaIluminacion;
import model.ValidacionException;
import repository.ReservaRepository;

public class PruebaRepositorio {
    public static void main(String[] args) {
        ReservaRepository repositorio = new ReservaRepository(new ReservaMySQLDAO(), new OrganizadorMySQLDAO());
        try {
            repositorio.cargarDesdeBaseDatos();
        } catch (PersistenciaException e) {
            System.out.println("ERROR -> " + e.getMessage());
            return;
        }
        System.out.println("=== Reservas cargadas desde MySQL ===");
        for (ReservaIluminacion reserva : repositorio.obtenerReservas()) {
            System.out.println(reserva.getCodigo() + " | " + reserva.getTipo() + " | "
                    + reserva.getOrganizador().getNombre() + " | " + reserva.getEstado()
                    + " | " + reserva.getValorFormateado());
        }
        System.out.println("Total: " + ReservaIluminacion.formatearPesos(repositorio.calcularTotal()));

        System.out.println();
        System.out.println("=== Búsquedas (sobrecarga de buscar) ===");
        System.out.println("buscar(\"lumen\") -> " + repositorio.buscar("lumen").size() + " reserva(s)");
        Organizador aurora = repositorio.buscarOrganizador("ENT-0001");
        System.out.println("buscar(ENT-0001) -> " + repositorio.buscar(aurora).size() + " reserva(s)");

        System.out.println();
        System.out.println("=== CRUD con la reserva temporal LUZ-0099 ===");
        Organizador estrella = repositorio.buscarOrganizador("ENT-0003");
        try {
            repositorio.registrar(new Proyector("LUZ-0099", "Prueba temporal del Repository", 2, estrella, "HD", "Trípode"));
            System.out.println("OK -> Registrar LUZ-0099");
            repositorio.avanzarEstado("LUZ-0099");
            System.out.println("OK -> Avanzar LUZ-0099 a En proceso");
            ReservaIluminacion temporal = repositorio.buscarPorCodigo("LUZ-0099");
            System.out.println("   Valor tras registrar: " + temporal.getValorFormateado());
            repositorio.actualizar(new Proyector("LUZ-0099", "Prueba temporal editada", 4, temporal.getEstado(),
                    estrella, "Full HD", "Mesa"));
            System.out.println("OK -> Editar LUZ-0099 a 4 jornadas Full HD");
            System.out.println("   Valor tras editar: " + repositorio.buscarPorCodigo("LUZ-0099").getValorFormateado());
            repositorio.eliminar("LUZ-0099");
            System.out.println("OK -> Eliminar LUZ-0099");
        } catch (ValidacionException e) {
            System.out.println("ERROR -> " + e.getMessage());
        } catch (PersistenciaException e) {
            System.out.println("ERROR -> " + e.getMessage());
        }
        System.out.println();
        System.out.println("=== Casos que DEBEN ser rechazados ===");
        try {
            repositorio.registrar(new FocoLED("LUZ-0001", "Duplicado", 1, aurora, 10, "Básico"));
            System.out.println("ERROR -> Código duplicado LUZ-0001: se esperaba un rechazo");
        } catch (ValidacionException e) {
            System.out.println("OK -> Código duplicado LUZ-0001: " + e.getMessage());
        }
        try {
            Organizador fantasma = new Organizador("ENT-0999", "Fantasma", "fantasma@prueba.cl");
            repositorio.registrar(new FocoLED("LUZ-0098", "Sin organizador", 1, fantasma, 10, "Básico"));
            System.out.println("ERROR -> Organizador no registrado ENT-0999: se esperaba un rechazo");
        } catch (ValidacionException e) {
            System.out.println("OK -> Organizador no registrado ENT-0999: " + e.getMessage());
        }
        try {
            ReservaIluminacion finalizada = repositorio.buscarPorCodigo("LUZ-0003");
            repositorio.actualizar(new FocoLED("LUZ-0003", "Intento de edición", 5, finalizada.getEstado(),
                    aurora, 100, "Básico"));
            System.out.println("ERROR -> R1: editar LUZ-0003 (Finalizada): se esperaba un rechazo");
        } catch (ValidacionException e) {
            System.out.println("OK -> R1: editar LUZ-0003 (Finalizada): " + e.getMessage());
        }
        try {
            repositorio.eliminar("LUZ-0003");
            System.out.println("ERROR -> R1: eliminar LUZ-0003 (Finalizada): se esperaba un rechazo");
        } catch (ValidacionException e) {
            System.out.println("OK -> R1: eliminar LUZ-0003 (Finalizada): " + e.getMessage());
        }
        try {
            repositorio.avanzarEstado("LUZ-0003");
            System.out.println("ERROR -> R1: avanzar LUZ-0003 (Finalizada): se esperaba un rechazo");
        } catch (ValidacionException e) {
            System.out.println("OK -> R1: avanzar LUZ-0003 (Finalizada): " + e.getMessage());
        }
        try {
            repositorio.eliminar("LUZ-0777");
            System.out.println("ERROR -> Eliminar código inexistente LUZ-0777: se esperaba un rechazo");
        } catch (ValidacionException e) {
            System.out.println("OK -> Eliminar código inexistente LUZ-0777: " + e.getMessage());
        }
    }
}
