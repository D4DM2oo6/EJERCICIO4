import java.util.*;

public class JuggerNog extends Bebida {
    public JuggerNog() { super("Jugger-Nog", "Vida +150 permanente."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        int antes = self.getVida();
        String r = self.recibirDaño(-150);
        return self.getNombre() + " bebe Jugger-Nog. " + r + " (+" + (self.getVida() - antes) + " HP)";
    }

    @Override
    public Bebida clonar() { return new JuggerNog(); }
}