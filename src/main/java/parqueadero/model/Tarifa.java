package parqueadero.model;

public class Tarifa {

    private Vehiculo.TipoVehiculo tipoVehiculo;
    private double precioPorHora;

    public Tarifa(Vehiculo.TipoVehiculo tipoVehiculo, double precioPorHora) {
        this.tipoVehiculo = tipoVehiculo;
        this.precioPorHora = precioPorHora;
    }

    public Vehiculo.TipoVehiculo getTipoVehiculo() { return tipoVehiculo; }
    public void setTipoVehiculo(Vehiculo.TipoVehiculo tipoVehiculo) { this.tipoVehiculo = tipoVehiculo; }

    public double getPrecioPorHora() { return precioPorHora; }
    public void setPrecioPorHora(double precioPorHora) { this.precioPorHora = precioPorHora; }

    @Override
    public String toString() {
        return String.format("%-12s -> $%.2f / hora", tipoVehiculo, precioPorHora);
    }
}
