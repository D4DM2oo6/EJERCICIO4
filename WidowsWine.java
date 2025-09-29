import java.util.*;

public class WidowsWine extends Bebida {
    public WidowsWine() { super("Widow's Wine", "Inmoviliza al enemigo 1 turno."); }
    @Override public boolean requiereObjetivo() { return true; }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        if (enemigos.isEmpty() || objetivoIndex == null) return "No hay objetivo para Widow's Wine.";
        Combatiente obj = enemigos.get(Math.max(0, Math.min(objetivoIndex, enemigos.size()-1)));
        obj.inmovilizar(1);
        return self.getNombre() + " lanza Widow's Wine: " + obj.getNombre() + " queda inmovilizado 1 turno.";
    }

    @Override
    public Bebida clonar() { return new WidowsWine(); }
}