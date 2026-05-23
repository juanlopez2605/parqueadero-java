package parqueadero.service;

import parqueadero.dao.VehiculoDAO;
import parqueadero.dao.VehiculoDAOImpl;
import parqueadero.model.Tarifa;
import parqueadero.model.Vehiculo;
import parqueadero.model.Vehiculo.TipoVehiculo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class ParqueaderoService {

    private final VehiculoDAO dao;
    private final Map<TipoVehiculo, Tarifa> tarifas;
    private final int capacidadMaxima;

    public ParqueaderoService(int capacidadMaxima) {
        this.dao = new VehiculoDAOImpl();
        this.capacidadMaxima = capacidadMaxima;
        this.tarifas = new HashMap<>();
        inicializarTarifas();
    }

    private void inicializarTarifas() {
        tarifas.put(TipoVehiculo.CARRO,     new Tarifa(TipoVehiculo.CARRO,      3000.0));
        tarifas.put(TipoVehiculo.MOTO,      new Tarifa(TipoVehiculo.MOTO,       1500.0));
        tarifas.put(TipoVehiculo.CAMION,    new Tarifa(TipoVehiculo.CAMION,     5000.0));
        tarifas.put(TipoVehiculo.BICICLETA, new Tarifa(TipoVehiculo.BICICLETA,   500.0));
    }

    // ─── CREATE ──────────────────────────────────────────────
    public String registrarEntrada(String placa, TipoVehiculo tipo, String propietario, String telefono) {
        if (dao.existePlaca(placa)) {
            return "❌ Ya existe un vehículo activo con la placa: " + placa.toUpperCase();
        }
        if (dao.contarActivos() >= capacidadMaxima) {
            return "❌ Parqueadero lleno. Capacidad máxima: " + capacidadMaxima;
        }
        if (placa == null || placa.trim().isEmpty()) {
            return "❌ La placa no puede estar vacía.";
        }

        Vehiculo v = new Vehiculo(0, placa, tipo, propietario, telefono);
        dao.registrarEntrada(v);
        return "✅ Entrada registrada. ID: " + v.getId() + " | Placa: " + v.getPlaca();
    }

    // ─── READ ────────────────────────────────────────────────
    public Optional<Vehiculo> buscarPorId(int id) {
        return dao.buscarPorId(id);
    }

    public Optional<Vehiculo> buscarPorPlaca(String placa) {
        return dao.buscarPorPlaca(placa);
    }

    public List<Vehiculo> listarActivos() {
        return dao.listarActivos();
    }

    public List<Vehiculo> listarTodos() {
        return dao.listarTodos();
    }

    public List<Vehiculo> listarHistorial() {
        return dao.listarHistorial();
    }

    // ─── UPDATE ──────────────────────────────────────────────
    public String actualizarVehiculo(int id, String nuevoNombre, String nuevoTelefono) {
        Optional<Vehiculo> opt = dao.buscarPorId(id);
        if (opt.isEmpty()) return "❌ No se encontró vehículo con ID: " + id;

        Vehiculo v = opt.get();
        if (!nuevoNombre.isBlank())   v.setPropietario(nuevoNombre);
        if (!nuevoTelefono.isBlank()) v.setTelefono(nuevoTelefono);

        dao.actualizar(v);
        return "✅ Vehículo ID " + id + " actualizado correctamente.";
    }

    // ─── DELETE / SALIDA ─────────────────────────────────────
    public String registrarSalida(String placa) {
        Optional<Vehiculo> opt = dao.buscarPorPlaca(placa);
        if (opt.isEmpty()) return "❌ No hay vehículo activo con placa: " + placa.toUpperCase();

        Vehiculo v = opt.get();
        dao.registrarSalida(placa);

        double total = calcularCobro(v);
        long minutos = Duration.between(v.getHoraEntrada(), LocalDateTime.now()).toMinutes();

        return String.format(
            "✅ Salida registrada\n   Placa: %s | Tiempo: %d min (%.1f h)\n   💰 Total a cobrar: $%.2f COP",
            v.getPlaca(), minutos, minutos / 60.0, total
        );
    }

    public String eliminarRegistro(int id) {
        if (dao.buscarPorId(id).isEmpty()) return "❌ No existe registro con ID: " + id;
        dao.eliminar(id);
        return "✅ Registro con ID " + id + " eliminado.";
    }

    // ─── LÓGICA DE COBRO ─────────────────────────────────────
    public double calcularCobro(Vehiculo v) {
        LocalDateTime salida = v.getHoraSalida() != null ? v.getHoraSalida() : LocalDateTime.now();
        long minutos = Duration.between(v.getHoraEntrada(), salida).toMinutes();
        double horas = Math.max(1, Math.ceil(minutos / 60.0)); // mínimo 1 hora
        Tarifa tarifa = tarifas.get(v.getTipo());
        return horas * tarifa.getPrecioPorHora();
    }

    // ─── ESTADÍSTICAS ────────────────────────────────────────
    public String getResumen() {
        int activos  = dao.contarActivos();
        int libres   = capacidadMaxima - activos;
        int historial = dao.listarHistorial().size();
        return String.format(
            "📊 RESUMEN DEL PARQUEADERO\n" +
            "   Capacidad total : %d\n" +
            "   Vehículos dentro: %d\n" +
            "   Espacios libres : %d\n" +
            "   Total atendidos : %d",
            capacidadMaxima, activos, libres, historial + activos
        );
    }

    public Map<TipoVehiculo, Tarifa> getTarifas() {
        return Collections.unmodifiableMap(tarifas);
    }

    public void actualizarTarifa(TipoVehiculo tipo, double nuevoPrecio) {
        tarifas.get(tipo).setPrecioPorHora(nuevoPrecio);
    }

    public int getCapacidadMaxima() { return capacidadMaxima; }
    public int getEspaciosLibres()  { return capacidadMaxima - dao.contarActivos(); }
}
