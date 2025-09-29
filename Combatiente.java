import java.util.*;

public abstract class Combatiente {
    protected String nombre;
    protected int vida;
    protected int ataqueBase;

    protected final List<Bebida> inventario = new ArrayList<>();

    protected int regenPerTurn    = 0, regenTurns = 0;
    protected double atkMult      = 1.0;  protected int atkMultTurns = 0;
    protected double dmgBonusMult = 1.0;  protected int dmgBonusTurns = 0;
    protected double critMult     = 1.0;  protected int critTurns = 0;
    protected int etherealDmg = 0, etherealTurns = 0;
    protected int armor = 0;
    protected boolean dyingWishActive = false, dyingWishUsada = false;
    protected int inmovilizadoTurns = 0;
    protected boolean zombshellActivo = false;

    private boolean perdioTurnoPorInmovilizado = false;

    public Combatiente(String nombre, int vida, int ataqueBase) {
        this.nombre = nombre;
        this.vida = Math.max(0, vida);
        this.ataqueBase = Math.max(0, ataqueBase);
    }

    public String inicioDeTurno(List<Combatiente> enemigos, Random rnd) {
        StringBuilder sb = new StringBuilder();

        perdioTurnoPorInmovilizado = false;
        if (inmovilizadoTurns > 0) {
            inmovilizadoTurns--;
            perdioTurnoPorInmovilizado = true;
            sb.append(nombre).append(" está inmovilizado y pierde su turno.\n");
        }

        if (regenTurns > 0 && regenPerTurn > 0) {
            int antes = vida;
            vida += regenPerTurn;
            regenTurns--;
            sb.append(nombre).append(" regenera ").append(regenPerTurn)
              .append(" HP (").append(antes).append("->").append(vida).append(").\n");
        }

        if (etherealTurns > 0 && etherealDmg > 0) {
            sb.append(nombre).append(" activa Ethereal Razor:\n");
            for (Combatiente e : enemigos) {
                if (!e.estaVivo()) continue;
                sb.append(" • ").append(e.recibirDaño(etherealDmg)).append("\n");
            }
            etherealTurns--;
        }

        return sb.toString().trim();
    }

    public boolean perdioTurnoEsteInicio() { return perdioTurnoPorInmovilizado; }

    public void finDeTurno() {
        if (atkMultTurns > 0) { atkMultTurns--; if (atkMultTurns == 0) atkMult = 1.0; }
        if (dmgBonusTurns > 0) { dmgBonusTurns--; if (dmgBonusTurns == 0) dmgBonusMult = 1.0; }
        if (critTurns > 0)     { critTurns--;     if (critTurns == 0)     critMult = 1.0; }
    }

    public String atacar(Combatiente objetivo, List<Combatiente> contextoEnemigos, Random rnd) {
        if (!estaVivo()) return nombre + " no puede atacar (KO).";
        int daño = calcularDaño();
        String resGolpe = objetivo.recibirDaño(daño);

        if (zombshellActivo && !objetivo.estaVivo()) {
            List<Combatiente> otros = new ArrayList<>();
            for (Combatiente c : contextoEnemigos) if (c != objetivo && c.estaVivo()) otros.add(c);
            if (!otros.isEmpty()) {
                Combatiente ady = otros.get(rnd.nextInt(otros.size()));
                resGolpe += "\nExplosión Zombshell: " + ady.recibirDaño(20);
            }
        }
        return nombre + " ataca por " + daño + " a " + objetivo.getNombre() + ". " + resGolpe;
    }

    public String recibirDaño(int daño) {
        int original = daño;
        if (armor > 0 && daño > 0) {
            int absorb = Math.min(armor, daño);
            armor -= absorb;
            daño -= absorb;
        }
        int antes = vida;
        vida -= Math.max(0, daño);

        if (vida <= 0 && dyingWishActive && !dyingWishUsada) {
            vida = 1;
            dyingWishUsada = true;
            return nombre + " recibe " + original + " (blindaje absorbió " + (original - daño)
                 + "), activa Dying Wish y queda en 1 HP.";
        }

        if (vida < 0) vida = 0;
        return nombre + " recibe " + original + " (blindaje absorbió " + (original - daño)
             + ") HP " + antes + "->" + vida;
    }

    public void setRegen(int porTurno, int turnos) { regenPerTurn = porTurno; regenTurns = turnos; }
    public void setAtkMult(double mult, int turnos) { atkMult = mult; atkMultTurns = turnos; }
    public void setDmgBonus(double mult, int turnos) { dmgBonusMult = mult; dmgBonusTurns = turnos; }
    public void setCrit(double mult, int turnos) { critMult = mult; critTurns = turnos; }
    public void setEthereal(int dmg, int turnos) { etherealDmg = dmg; etherealTurns = turnos; }
    public void addArmor(int cantidad) { armor += cantidad; }
    public void activarDyingWish() { dyingWishActive = true; }
    public void inmovilizar(int turnos) { inmovilizadoTurns = Math.max(inmovilizadoTurns, turnos); }
    public void activarZombshell() { zombshellActivo = true; }

    public boolean estaVivo() { return vida > 0; }
    public void agregarBebida(Bebida b) { inventario.add(b); }
    public void removerBebida(int idx) { inventario.remove(idx); }

    public String getNombre() { return nombre; }
    public int getVida() { return vida; }
    public int getAtaqueBase() { return ataqueBase; }

    public int getAtaqueActual() {
        double mult = atkMult * dmgBonusMult * critMult;
        return (int)Math.round(ataqueBase * mult);
    }

    public String estadoBuffs() {
        List<String> t = new ArrayList<>();
        if (atkMultTurns > 0)  t.add("x" + atkMult + " (" + atkMultTurns + ")");
        if (dmgBonusTurns > 0) t.add("+33%(" + dmgBonusTurns + ")");
        if (critTurns > 0)     t.add("+40%(" + critTurns + ")");
        if (regenTurns > 0)    t.add("regen" + regenPerTurn + "x" + regenTurns);
        if (etherealTurns > 0) t.add("eth" + etherealDmg + "x" + etherealTurns);
        if (armor > 0)         t.add("arm:" + armor);
        if (inmovilizadoTurns>0) t.add("imm:" + inmovilizadoTurns);
        if (dyingWishActive && !dyingWishUsada) t.add("DW");
        if (zombshellActivo)   t.add("ZS");
        return t.isEmpty() ? "" : " {" + String.join(", ", t) + "}";
    }

    public List<Bebida> getInventario() { return inventario; }

    // ---- helpers ----
    private int calcularDaño() {
        double mult = atkMult * dmgBonusMult * critMult;
        return Math.max(1, (int)Math.round(ataqueBase * mult));
    }
}