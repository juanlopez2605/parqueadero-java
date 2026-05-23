package parqueadero.dao;

import parqueadero.model.Vehiculo;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

public class VehiculoDAOImpl implements VehiculoDAO {

    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final AtomicInteger contadorId = new AtomicInteger(1);

    @Override
    public void registrarEntrada(Vehiculo vehiculo) {
        vehiculo.setId(contadorId.getAndIncrement());
        vehiculos.add(vehiculo);
        System.out.println("Vehículo registrado con ID: " + vehiculo.getId());
    }

    @Override
    public Optional<Vehiculo> buscarPorId(int id) {
        return vehiculos.stream()
                .filter(v -> v.getId() == id)
                .findFirst();
    }

    @Override
    public Optional<Vehiculo> buscarPorPlaca(String placa) {
        return vehiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa) && v.isActivo())
                .findFirst();
    }

    @Override
    public List<Vehiculo> listarTodos() {
        return Collections.unmodifiableList(vehiculos);
    }

    @Override
    public List<Vehiculo> listarActivos() {
        return vehiculos.stream()
                .filter(Vehiculo::isActivo)
                .collect(Collectors.toList());
    }

    @Override
    public List<Vehiculo> listarHistorial() {
        return vehiculos.stream()
                .filter(v -> !v.isActivo())
                .collect(Collectors.toList());
    }

    @Override
    public boolean actualizar(Vehiculo vehiculoActualizado) {
        for (int i = 0; i < vehiculos.size(); i++) {
            if (vehiculos.get(i).getId() == vehiculoActualizado.getId()) {
                vehiculos.set(i, vehiculoActualizado);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean registrarSalida(String placa) {
        Optional<Vehiculo> vehiculo = buscarPorPlaca(placa);
        if (vehiculo.isPresent()) {
            vehiculo.get().setHoraSalida(LocalDateTime.now());
            vehiculo.get().setActivo(false);
            return true;
        }
        return false;
    }

    @Override
    public boolean eliminar(int id) {
        return vehiculos.removeIf(v -> v.getId() == id);
    }

    @Override
    public int contarActivos() {
        return (int) vehiculos.stream().filter(Vehiculo::isActivo).count();
    }

    @Override
    public boolean existePlaca(String placa) {
        return vehiculos.stream()
                .anyMatch(v -> v.getPlaca().equalsIgnoreCase(placa) && v.isActivo());
    }
}
