import java.util.Random;

// defines the available pokemon types
enum Type {
    GRASS, FIRE, ELECTRIC, WATER;

    // determines if a type has an advantage over another type
    public boolean strongAgainst(Type opponent) {
        return (this == FIRE && opponent == GRASS)
            || (this == GRASS && opponent == WATER)
            || (this == WATER && opponent == FIRE)
            || (this == ELECTRIC && opponent == WATER);
    }
}


// interface defining healing behavior
interface Healable {
    int heal(int amount);
}


// interface defining defending behavior
interface Defendable {
    void defend();
}


// abstract parent class containing shared pokemon behavior
// demonstrates abstraction and encapsulation
abstract class Pokemon implements Healable, Defendable {

    private final String name;
    private final Type type;
    private final int maxHP;
    private final int attackPoints;
    private final int speed;

    private int hp;
    private boolean defending;
    private boolean attackBoost;

    // initializes the common attributes of a pokemon
    public Pokemon(String name, Type type, int hp,
                   int attackPoints, int speed) {

        this.name = name;
        this.type = type;
        this.maxHP = hp;
        this.hp = hp;
        this.attackPoints = attackPoints;
        this.speed = speed;
    }

    // getters allow controlled access to private attributes
    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public int getHP() {
        return hp;
    }

    public int getMaxHP() {
        return maxHP;
    }

    public int getAttackPoints() {
        return attackPoints;
    }

    public int getSpeed() {
        return speed;
    }

    // checks if the pokemon has an attack boost available
    public boolean hasAttackBoost() {
        return attackBoost;
    }

    // determines if the pokemon has health remaining
    public boolean isAlive() {
        return hp > 0;
    }

    // reduces the pokemon's health when receiving damage
    public int takeDamage(int damage) {

        // defending reduces incoming damage by approximately half
        if (defending) {
            damage = (damage + 1) / 2;
        }

        int lost = Math.min(hp, Math.max(0, damage));
        hp -= lost; // prevents health from becoming negative

        return lost;
    }

    // implements the behavior defined by the healable interface
    @Override
    public int heal(int amount) {

        // fainted pokemon cannot be healed
        if (!isAlive()) {
            return 0;
        }

        int restored = Math.min(Math.max(0, amount), maxHP - hp);

        hp += restored; // prevents health from exceeding maximum health

        return restored;
    }

    // implements the behavior defined by the defendable interface
    @Override
    public void defend() {
        defending = true;
        attackBoost = true; // boosts the next attack without stacking
    }

    // removes defense at the end of the round
    public void resetDefense() {
        defending = false;
    }

    // returns a string containing the pokemon's statistics
    public String stats() {
        return name + " | Type: " + type
            + " | HP: " + hp + "/" + maxHP
            + " | Attack: " + attackPoints
            + " | Speed: " + speed;
    }

    // abstract methods must be implemented by each subclass
    public abstract String about();

    public abstract String sprite();

    public abstract AttackResult attack(Pokemon victim, Random random);

    // handles the shared attack calculations for all pokemon
    // protected allows subclasses to access this method
    protected AttackResult useMove(String move, Pokemon victim,
                                   Random random) {

        int damage = Math.max(1, attackPoints + random.nextInt(7) - 3);

        boolean effective = type.strongAgainst(victim.getType());
        boolean critical = random.nextInt(10) == 0; // 10 percent chance
        boolean boosted = attackBoost;
        boolean blocked = victim.defending;

        // increases damage by 50 percent for type advantages
        if (effective) {
            damage = damage * 3 / 2;
        }

        // increases damage by 25 percent after defending
        if (boosted) {
            damage = damage * 5 / 4;
            attackBoost = false; // consumes the boost after attacking
        }

        // doubles damage for a critical hit
        if (critical) {
            damage *= 2;
        }

        int previousHP = victim.getHP();
        int lost = victim.takeDamage(damage);

        // returns the attack information to the battle class
        return new AttackResult(
            move, lost, previousHP, victim.getHP(),
            effective, critical, boosted, blocked
        );
    }
}


// stores information about the outcome of an attack
// separates attack calculations from terminal output
class AttackResult {

    final String move;
    final int damage;
    final int previousHP;
    final int remainingHP;

    final boolean effective;
    final boolean critical;
    final boolean boosted;
    final boolean blocked;

    // initializes the results produced by an attack
    AttackResult(String move, int damage, int previousHP,
                 int remainingHP, boolean effective,
                 boolean critical, boolean boosted,
                 boolean blocked) {

        this.move = move;
        this.damage = damage;
        this.previousHP = previousHP;
        this.remainingHP = remainingHP;
        this.effective = effective;
        this.critical = critical;
        this.boosted = boosted;
        this.blocked = blocked;
    }
}


// inherits attributes and behavior from the pokemon parent class
class Bulbasaur extends Pokemon {

    // calls the parent constructor using bulbasaur's attributes
    public Bulbasaur() {
        super("Bulbasaur", Type.GRASS, 110, 18, 45);
    }

    // overrides the abstract description method
    @Override
    public String about() {
        return "Carries a seed on its back.";
    }

    // returns bulbasaur's ascii sprite
    @Override
    public String sprite() {
        return "   /\\_/\\  @\n"
             + "  ( o.o ) /|\\\n"
             + "   /___\\_/ ";
    }

    // overrides the abstract attack method with a unique move
    @Override
    public AttackResult attack(Pokemon victim, Random random) {
        return useMove("Vine Whip", victim, random);
    }
}


// inherits attributes and behavior from the pokemon parent class
class Charmander extends Pokemon {

    // initializes charmander using the parent constructor
    public Charmander() {
        super("Charmander", Type.FIRE, 90, 22, 65);
    }

    // returns charmander's description
    @Override
    public String about() {
        return "Has a flame on its tail.";
    }

    // returns charmander's ascii sprite
    @Override
    public String sprite() {
        return "    /\\_\n"
             + "   (o  )   *\n"
             + "   /|_|\\__/ ";
    }

    // implements charmander's unique attack
    @Override
    public AttackResult attack(Pokemon victim, Random random) {
        return useMove("Ember", victim, random);
    }
}


// inherits attributes and behavior from the pokemon parent class
class Pikachu extends Pokemon {

    // initializes pikachu using the parent constructor
    public Pikachu() {
        super("Pikachu", Type.ELECTRIC, 80, 25, 90);
    }

    // returns pikachu's description
    @Override
    public String about() {
        return "Stores electricity in its cheeks.";
    }

    // returns pikachu's ascii sprite
    @Override
    public String sprite() {
        return "    /\\ /\\\n"
             + "   (o . o)  /Z\n"
             + "    /___\\__/ ";
    }

    // implements pikachu's unique attack
    @Override
    public AttackResult attack(Pokemon victim, Random random) {
        return useMove("Thunderbolt", victim, random);
    }
}


// inherits attributes and behavior from the pokemon parent class
class Squirtle extends Pokemon {

    // initializes squirtle using the parent constructor
    public Squirtle() {
        super("Squirtle", Type.WATER, 120, 16, 43);
    }

    // returns squirtle's description
    @Override
    public String about() {
        return "Uses its shell for protection.";
    }

    // returns squirtle's ascii sprite
    @Override
    public String sprite() {
        return "     __\n"
             + "    (o )\n"
             + "   /(__)\\";
    }

    // implements squirtle's unique attack
    @Override
    public AttackResult attack(Pokemon victim, Random random) {
        return useMove("Water Gun", victim, random);
    }
}
