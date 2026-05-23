package parqueadero.ui;

import parqueadero.model.Vehiculo;
import parqueadero.model.Vehiculo.TipoVehiculo;
import parqueadero.service.ParqueaderoService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuConsola {

    private final ParqueaderoService service;
    private final Scanner sc;

    public MenuConsola(ParqueaderoService service) {
        this.service = service;
        this.sc = new Scanner(System.in);
    }

    public void iniciar() {
        System.out.println("SISTEMA PARQUEADERO v1");

        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenuPrincipal();
            int opcion = leerEntero(" Seleccione una opción: ");
            switch (opcion) {
                case 1  -> menuRegistrarEntrada();
                case 2  -> menuBuscar();
                case 3  -> menuListar();
                case 4  -> menuActualizar();
                case 5  -> menuRegistrarSalida();
                case 6  -> menuEliminar();
                case 7  -> menuTarifas();
                case 8  -> System.out.println(service.getResumen());
                case 0  -> { ejecutando = false; System.out.println(" ¡Hasta luego!"); }
                default -> System.out.println(" Opción inválida.");
            }
            if (ejecutando) pausar();
        }
    }

    // ─── MENÚ PRINCIPAL ──────────────────────────────────────
    private void mostrarMenuPrincipal() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.printf("│  Espacios libres: %-3d / %-3d           │%n",
                service.getEspaciosLibres(), service.getCapacidadMaxima());
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. Registrar entrada (CREATE)       │");
        System.out.println("│  2. Buscar vehículo  (READ)          │");
        System.out.println("│  3. Listar vehículos (READ)          │");
        System.out.println("│  4. Actualizar datos (UPDATE)        │");
        System.out.println("│  5. Registrar salida (DELETE/OUT)    │");
        System.out.println("│  6. Eliminar registro                │");
        System.out.println("│  7. Ver / Editar tarifas             │");
        System.out.println("│  8. Resumen del parqueadero          │");
        System.out.println("│  0. Salir                            │");
        System.out.println("└─────────────────────────────────────┘");
    }

    // ─── 1. CREATE ────────────────────────────────────────────
    private void menuRegistrarEntrada() {
        System.out.println("\n── REGISTRAR ENTRADA ──");
        String placa = leerTexto("Placa del vehículo: ").toUpperCase();
        TipoVehiculo tipo = seleccionarTipo();
        String propietario = leerTexto("Nombre del propietario: ");
        String telefono    = leerTexto("Teléfono (opcional): ");

        System.out.println(service.registrarEntrada(placa, tipo, propietario, telefono));
    }

    // ─── 2. READ / BUSCAR ────────────────────────────────────
    private void menuBuscar() {
        System.out.println("\n── BUSCAR VEHÍCULO ──");
        System.out.println("1. Por ID");
        System.out.println("2. Por placa");
        int op = leerEntero("Opción: ");

        Optional<Vehiculo> resultado = Optional.empty();
        if (op == 1) {
            int id = leerEntero("ID: ");
            resultado = service.buscarPorId(id);
        } else if (op == 2) {
            String placa = leerTexto("Placa: ");
            resultado = service.buscarPorPlaca(placa);
        }

        if (resultado.isPresent()) {
            imprimirEncabezado();
            System.out.println(resultado.get());
        } else {
            System.out.println(" Vehículo no encontrado.");
        }
    }

    // ─── 3. READ / LISTAR ────────────────────────────────────
    private void menuListar() {
        System.out.println("\n── LISTAR VEHÍCULOS ──");
        System.out.println("1. Solo activos (en parqueadero)");
        System.out.println("2. Historial (ya salieron)");
        System.out.println("3. Todos");
        int op = leerEntero("Opción: ");

        List<Vehiculo> lista = switch (op) {
            case 1  -> service.listarActivos();
            case 2  -> service.listarHistorial();
            default -> service.listarTodos();
        };

        if (lista.isEmpty()) {
            System.out.println(" No hay registros.");
            return;
        }
        imprimirEncabezado();
        lista.forEach(System.out::println);
        System.out.println("Total: " + lista.size() + " vehículo(s).");
    }

    // ─── 4. UPDATE ────────────────────────────────────────────
    private void menuActualizar() {
        System.out.println("\n── ACTUALIZAR DATOS ──");
        int id = leerEntero("ID del vehículo a actualizar: ");
        Optional<Vehiculo> opt = service.buscarPorId(id);
        if (opt.isEmpty()) { System.out.println(" No encontrado."); return; }

        Vehiculo v = opt.get();
        System.out.println("Datos actuales: " + v);
        System.out.println("(Deje en blanco para no cambiar)");

        String nombre   = leerTexto("Nuevo nombre [" + v.getPropietario() + "]: ");
        String telefono = leerTexto("Nuevo teléfono [" + v.getTelefono() + "]: ");

        System.out.println(service.actualizarVehiculo(id, nombre, telefono));
    }

    // ─── 5. SALIDA ────────────────────────────────────────────
    private void menuRegistrarSalida() {
        System.out.println("\n── REGISTRAR SALIDA ──");
        String placa = leerTexto("Placa del vehículo: ");
        System.out.println(service.registrarSalida(placa));
    }

    // ─── 6. DELETE ────────────────────────────────────────────
    private void menuEliminar() {
        System.out.println("\n── ELIMINAR REGISTRO ──");
        int id = leerEntero("ID a eliminar: ");
        System.out.print("¿Confirmar eliminación? (s/n): ");
        String conf = sc.nextLine().trim().toLowerCase();
        if (conf.equals("s")) {
            System.out.println(service.eliminarRegistro(id));
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    // ─── 7. TARIFAS ───────────────────────────────────────────
    private void menuTarifas() {
        System.out.println("\n── TARIFAS ($ COP / hora) ──");
        service.getTarifas().values().forEach(System.out::println);
        System.out.print("\n¿Desea modificar alguna tarifa? (s/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("s")) {
            TipoVehiculo tipo  = seleccionarTipo();
            double nuevoPrecio = leerDouble("Nuevo precio por hora: $");
            service.actualizarTarifa(tipo, nuevoPrecio);
            System.out.println(" Tarifa actualizada.");
        }
    }

    // ─── HELPERS ─────────────────────────────────────────────
    private TipoVehiculo seleccionarTipo() {
        System.out.println("Tipo de vehículo:");
        TipoVehiculo[] tipos = TipoVehiculo.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, tipos[i]);
        }
        int idx;
        do {
            idx = leerEntero("Seleccione (1-" + tipos.length + "): ") - 1;
        } while (idx < 0 || idx >= tipos.length);
        return tipos[idx];
    }

    private void imprimirEncabezado() {
        System.out.println("─".repeat(95));
        System.out.printf("%-5s %-10s %-12s %-22s %-20s %s%n",
                "ID", "Placa", "Tipo", "Propietario", "Entrada", "Estado");
        System.out.println("─".repeat(95));
    }

    private String leerTexto(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println(" Ingrese un número válido."); }
        }
    }

    private double leerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Ingrese un valor numérico."); }
        }
    }

    private void pausar() {
        System.out.print("\nPresione ENTER para continuar...");
        sc.nextLine();
    }
}
