package parqueadero;

import parqueadero.service.ParqueaderoService;
import parqueadero.ui.MenuConsola;

public class Main {

    public static void main(String[] args) {
        // Capacidad máxima del parqueadero: 50 vehículos
        ParqueaderoService service = new ParqueaderoService(50);
        MenuConsola menu = new MenuConsola(service);
        menu.iniciar();
    }
}
