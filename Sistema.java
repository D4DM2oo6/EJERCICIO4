import java.util.*;

public class Sistema {

    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<Enemigo> enemigos = new ArrayList<>();
    private final List<Bebida> catalogo = new ArrayList<>();
    private final Random rnd = new Random();
    private final Scanner sc = new Scanner(System.in);

    public Sistema() { cargarCatalogo(); }

    public void ejecutar() {
        System.out.println("=== Juego por Turnos ===");

        // --- Mostrar stats de clases antes de elegir cantidades ---
        mostrarClasesYStats();

        // --- Elegir cantidades con referencia visible ---
        int cantG = pedirMin("¿Cuántos Guerreros? (mín 1): ", 1);
        int cantE = pedirMin("¿Cuántos Exploradores? (mín 1): ", 1);
        int cantZ = pedirMin("¿Cuántos Zombies? (mín 1): ", 1);
        int cantA = pedirMin("¿Cuántas Amalgamas? (mín 1): ", 1);

        iniciarJuego(cantG, cantE, cantZ, cantA);

        // --- Selección de bebidas con menú detallado (nombre + efecto) ---
        elegirBebidasParaJugadores();

        // --- Bucle principal de batalla ---
        boolean enCurso = !batallaTerminada();
        while (enCurso) {

            System.out.println("\n--- ESTADO ---");
            System.out.println(estado());

            // Turnos de jugadores
            for (int i = 0; i < jugadores.size(); i++) {
                if (batallaTerminada()) { enCurso = false; break; }
                Jugador j = jugadores.get(i);
                if (!j.estaVivo()) continue;

                // Efectos de inicio de turno
                String pre = j.inicioDeTurno(enemigosComoCombatientes(), rnd);
                if (!pre.isEmpty()) System.out.println(pre);
                if (j.perdioTurnoEsteInicio()) {
                    j.finDeTurno();
                    removerMuertos();
                    continue;
                }

                // Acción del jugador
                System.out.println("\nTurno de " + j.getNombre());
                System.out.println("1) Atacar   2) Usar bebida   3) Pasar");
                int op = pedirRango("Elige: ", 1, 3);

                if (op == 1) {
                    if (enemigos.isEmpty()) {
                        System.out.println("No hay enemigos.");
                    } else {
                        mostrarEnemigos();
                        int ie = pedirRango("Objetivo: ", 1, enemigos.size()) - 1;
                        Combatiente objetivo = enemigos.get(ie);
                        String res = j.atacar(objetivo, enemigosComoCombatientes(), rnd);
                        System.out.println(res);
                    }
                } else if (op == 2) {
                    List<Bebida> inv = j.getInventario();
                    if (inv.isEmpty()) {
                        System.out.println("No tienes bebidas.");
                    } else {
                        mostrarInventario(inv);
                        int ib = pedirRango("Bebida: ", 1, inv.size()) - 1;
                        Bebida b = inv.get(ib);
                        Integer idxObj = null;
                        if (b.requiereObjetivo()) {
                            if (enemigos.isEmpty()) {
                                System.out.println("No hay enemigos para esa bebida.");
                                j.finDeTurno(); removerMuertos();
                                continue;
                            }
                            mostrarEnemigos();
                            idxObj = pedirRango("Objetivo de la bebida: ", 1, enemigos.size()) - 1;
                        }
                        String res = b.usarBebida(j, jugadoresComoCombatientes(), enemigosComoCombatientes(), idxObj, rnd);
                        System.out.println(res);
                        j.removerBebida(ib); // consumir
                    }
                } else {
                    System.out.println(j.getNombre() + " pasa su turno.");
                }

                // Fin de turno (tick de buffs)
                j.finDeTurno();
                removerMuertos();
            }
            if (!enCurso) break;

            // Turnos de enemigos
            for (int i = 0; i < enemigos.size(); i++) {
                if (batallaTerminada()) { enCurso = false; break; }
                Enemigo e = enemigos.get(i);
                if (!e.estaVivo()) continue;

                String pre = e.inicioDeTurno(jugadoresComoCombatientes(), rnd);
                if (!pre.isEmpty()) System.out.println(pre);
                if (e.perdioTurnoEsteInicio()) {
                    e.finDeTurno();
                    removerMuertos();
                    continue;
                }

                String ev = e.tomarTurno(jugadoresComoCombatientes(), rnd);
                if (!ev.isEmpty()) System.out.println(ev);

                // Mutación de Zombie -> Amalgama
                if (ev.contains("[MUTAR]")) {
                    Enemigo nuevo = new Amalgama(e.getNombre().replace("Zombie", "Amalgama"));
                    enemigos.set(i, nuevo);
                    System.out.println(">> " + e.getNombre() + " se transformó en " + nuevo.getNombre());
                }

                e.finDeTurno();
                removerMuertos();
            }
        }

        System.out.println("\n=== FIN DE BATALLA ===");
        System.out.println(resultadoFinal());
    }

    // ------------------- Pantallas de selección -------------------

    private void mostrarClasesYStats() {
        System.out.println("\n== Referencia de Clases ==");
        System.out.println("[JUGADORES]");
        System.out.println("  Guerrero   -> HP: 500 | ATK: 50 | Inventario: 4 bebidas | Rasgos: Doble ataque base del diseño, más fuerza (ya aplicado en stats)");
        System.out.println("  Explorador -> HP: 250 | ATK: 25 | Inventario: 8 bebidas | Rasgos: Doble espacio (ya aplicado en capacidad)");

        System.out.println("\n[ENEMIGOS]");
        System.out.println("  Zombie     -> HP: 250 | ATK: 20 | Especial: 10% de probabilidad de mutar a Amalgama");
        System.out.println("  Amalgama   -> HP: 500 | ATK: 50 | Especial: 'Absorción' (da 20 a todos los jugadores y se cura 50 en su turno)");
    }

    private void elegirBebidasParaJugadores() {
        System.out.println("\n== Selección de bebidas ==");
        System.out.println("(Verás un menú con el efecto de cada bebida.)");
        for (Jugador j : jugadores) {
            int cap = (j instanceof Guerrero) ? 4 : 8;
            System.out.println("\n" + j.getNombre() + " puede elegir hasta " + cap + " bebidas.");
            int n = pedirRango("¿Cuántas?: ", 0, cap);

            for (int k = 0; k < n; k++) {
                mostrarCatalogoDetallado();
                int op = pedirRango("Elige bebida #" + (k + 1) + ": ", 1, catalogo.size()) - 1;
                j.agregarBebida(catalogo.get(op).clonar());
                System.out.println("  + Agregada.");
            }
        }
    }

    // ------------------- Setup -------------------
    private void iniciarJuego(int g, int ex, int z, int a) {
        jugadores.clear(); enemigos.clear();
        for (int i = 0; i < g;  i++) jugadores.add(new Guerrero("Guerrero#" + (i + 1)));
        for (int i = 0; i < ex; i++) jugadores.add(new  Explorador("Explorador#" + (i + 1)));
        for (int i = 0; i < z;  i++) enemigos.add(new Zombie("Zombie#" + (i + 1)));
        for (int i = 0; i < a;  i++) enemigos.add(new Amalgama("Amalgama#" + (i + 1)));
    }

    private void cargarCatalogo() {
        catalogo.clear();
        catalogo.add(new JuggerNog());
        catalogo.add(new QuickRevive());
        catalogo.add(new DobleShotRootBeer());
        catalogo.add(new DeadshotDaiquiri());
        catalogo.add(new DoubleTapRootBeer());
        catalogo.add(new WidowsWine());
        catalogo.add(new EtherealRazor());
        catalogo.add(new DyingWish());
        catalogo.add(new VictoriousTortoise());
        catalogo.add(new Zombshell());
    }

    // ------------------- Estado y utilidades -------------------
    private String estado() {
        StringBuilder sb = new StringBuilder();
        sb.append("[JUGADORES]\n");
        for (Jugador j : jugadores)
            sb.append(" - ").append(j.getNombre()).append(" HP:").append(j.getVida())
              .append(" ATK:").append(j.getAtaqueActual()).append(j.estadoBuffs()).append("\n");
        sb.append("[ENEMIGOS]\n");
        for (Enemigo e : enemigos)
            sb.append(" - ").append(e.getNombre()).append(" HP:").append(e.getVida())
              .append(" ATK:").append(e.getAtaqueActual()).append(e.estadoBuffs()).append("\n");
        return sb.toString();
    }

    private boolean batallaTerminada() {
        boolean ev = enemigos.stream().anyMatch(Combatiente::estaVivo);
        boolean jv = jugadores.stream().anyMatch(Combatiente::estaVivo);
        return !ev || !jv;
    }

    private String resultadoFinal() {
        boolean ev = enemigos.stream().anyMatch(Combatiente::estaVivo);
        boolean jv = jugadores.stream().anyMatch(Combatiente::estaVivo);
        if (jv && !ev) return "¡Victoria de los jugadores!";
        if (!jv && ev) return "Derrota: ganan los enemigos.";
        return "Batalla inconclusa.";
    }

    private void removerMuertos() {
        enemigos.removeIf(x -> !x.estaVivo());
        jugadores.removeIf(x -> !x.estaVivo());
    }

    // --- Menús de apoyo ---

    private void mostrarCatalogoDetallado() {
        System.out.println("\nCatálogo de bebidas (elige por número):");
        for (int i = 0; i < catalogo.size(); i++) {
            Bebida b = catalogo.get(i);
            System.out.println((i + 1) + ") " + b.getNombre() + " - " + b.getDescripcion());
        }
        System.out.println("Notas:");
        System.out.println(" • Quick-Revive: +20 HP al inicio de turno por 2 turnos.");
        System.out.println(" • DobleShot Root Beer: x2 ataque por 1 turno (afecta tu siguiente ataque).");
        System.out.println(" • Deadshot Daiquiri: +40% daño por 2 turnos.");
        System.out.println(" • DoubleTap Root Beer: +33% daño por 1 turno.");
        System.out.println(" • Widow's Wine: inmoviliza a 1 enemigo 1 turno (pierde su próximo turno).");
        System.out.println(" • Ethereal Razor: 10 de daño a todos los enemigos al inicio de tus próximos 2 turnos.");
        System.out.println(" • Dying Wish: si te matan, 1 vez quedas a 1 HP.");
        System.out.println(" • Victorious Tortoise: blindaje +40 (absorbe daño).");
        System.out.println(" • Zombshell: si matas, hace 20 de daño a un enemigo adyacente aleatorio.");
    }

    private void mostrarEnemigos() {
        System.out.println("Enemigos:");
        for (int i = 0; i < enemigos.size(); i++) {
            Enemigo e = enemigos.get(i);
            System.out.println((i + 1) + ") " + e.getNombre() + " [HP " + e.getVida() + " | ATK " + e.getAtaqueActual() + "]");
        }
    }

    private void mostrarInventario(List<Bebida> inv) {
        System.out.println("Inventario:");
        for (int i = 0; i < inv.size(); i++) {
            System.out.println((i + 1) + ") " + inv.get(i).getNombre());
        }
    }

    // --- inputs ---
    private int pedirMin(String prompt, int min) {
        int v;
        do { System.out.print(prompt); v = leerInt(); } while (v < min);
        return v;
    }
    private int pedirRango(String prompt, int min, int max) {
        int v;
        do { System.out.print(prompt); v = leerInt(); } while (v < min || v > max);
        return v;
    }
    private int leerInt() {
        while (!sc.hasNextInt()) sc.next();
        return sc.nextInt();
    }

    // --- vistas auxiliares ---
    private List<Combatiente> jugadoresComoCombatientes() { return new ArrayList<>(jugadores); }
    private List<Combatiente> enemigosComoCombatientes()  { return new ArrayList<>(enemigos); }
}