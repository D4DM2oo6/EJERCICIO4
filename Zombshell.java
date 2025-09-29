import java.util.*;

public class Zombshell extends Bebida {
    public Zombshell() { super("Zombshell", "Si matas, explota y hiere a un adyacente (20)."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.activarZombshell();
        return self.getNombre() + " activa Zombshell: explosión si elimina a un enemigo.";
    }

    @Override
    public Bebida clonar() { return new Zombshell(); }
}