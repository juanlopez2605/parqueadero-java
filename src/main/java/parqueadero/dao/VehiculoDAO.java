package parqueadero.dao;

import parqueadero.model.Vehiculo;
import java.util.List;
import java.util.Optional;

public interface VehiculoDAO {

    // CREATE
    void registrarEntrada(Vehiculo vehiculo);

    // READ
    Optional<Vehiculo> buscarPorId(int id);
    Optional<Vehiculo> buscarPorPlaca(String placa);
    List<Vehiculo> listarTodos();
    List<Vehiculo> listarActivos();
    List<Vehiculo> listarHistorial();

    // UPDATE
    boolean actualizar(Vehiculo vehiculo);
    boolean registrarSalida(String placa);

    // DELETE
    boolean eliminar(int id);

    // Utils
    int contarActivos();
    boolean existePlaca(String placa);
}
