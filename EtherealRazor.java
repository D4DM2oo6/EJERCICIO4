import java.util.*;

public class EtherealRazor extends Bebida {
    public EtherealRazor() { super("Ethereal Razor", "10 de daño a todos los enemigos al inicio de tus próximos 2 turnos."); }

    @Override
    public String usarBebida(Combatiente self, List<Combatiente> aliados, List<Combatiente> enemigos, Integer objetivoIndex, Random rnd) {
        self.setEthereal(10, 2);
        return self.getNombre() + " activa Ethereal Razor: 10 de daño al inicio de 2 turnos.";
    }

    @Override
    public Bebida clonar() { return new EtherealRazor(); }
}