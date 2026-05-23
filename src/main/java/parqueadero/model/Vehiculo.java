package parqueadero.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Vehiculo {

    public enum TipoVehiculo {
        CARRO, MOTO, CAMION, BICICLETA
    }

    private int id;
    private String placa;
    private TipoVehiculo tipo;
    private String propietario;
    private String telefono;
    private LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private boolean activo; // true = está en el parqueadero

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Vehiculo() {}

    public Vehiculo(int id, String placa, TipoVehiculo tipo, String propietario, String telefono) {
        this.id = id;
        this.placa = placa.toUpperCase().trim();
        this.tipo = tipo;
        this.propietario = propietario;
        this.telefono = telefono;
        this.horaEntrada = LocalDateTime.now();
        this.activo = true;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa.toUpperCase().trim(); }

    public TipoVehiculo getTipo() { return tipo; }
    public void setTipo(TipoVehiculo tipo) { this.tipo = tipo; }

    public String getPropietario() { return propietario; }
    public void setPropietario(String propietario) { this.propietario = propietario; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDateTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalDateTime horaEntrada) { this.horaEntrada = horaEntrada; }

    public LocalDateTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalDateTime horaSalida) { this.horaSalida = horaSalida; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getHoraEntradaFormateada() {
        return horaEntrada != null ? horaEntrada.format(FORMATTER) : "N/A";
    }

    public String getHoraSalidaFormateada() {
        return horaSalida != null ? horaSalida.format(FORMATTER) : "En parqueadero";
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Placa: %-8s | Tipo: %-10s | Propietario: %-20s | Entrada: %s | Estado: %s",
                id, placa, tipo, propietario, getHoraEntradaFormateada(), activo ? "ACTIVO" : "RETIRADO");
    }
}
