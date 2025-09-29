import java.util.*;

public class Amalgama extends Zombie {

    public Amalgama(String nombre) {
        super(nombre);
        this.vida = 500;
        this.ataqueBase = 50;
        this.probMutar = 0.0;
    }

    @Override
    public String tomarTurno(List<Combatiente> jugadores, Random rnd) {
        String pre = inicioDeTurno(jugadores, rnd);
        StringBuilder sb = new StringBuilder();
        if (!pre.isEmpty()) { sb.append(pre); if (perdioTurnoEsteInicio()) return sb.toString(); }

        sb.append(nombre).append(" desata 'Absorción':\n");
        for (Combatiente j : jugadores) {
            if (!j.estaVivo()) continue;
            sb.append(" • ").append(j.recibirDaño(20)).append("\n");
        }
        int antes = vida;
        vida += 50;
        sb.append(" • ").append(nombre).append(" se cura 50 (").append(antes).append("->").append(vida).append(")");
        return sb.toString().trim();
    }
}