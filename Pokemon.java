import java.util.Random;

// enum containing the available pokemon types
enum Type {
    GRASS, FIRE, ELECTRIC, WATER;

    // determines whether a type is strong against another type
    public boolean strongAgainst(Type opponent) {
        return (this == FIRE && opponent == GRASS)
            || (this == GRASS && opponent == WATER)
            || (this == WATER && opponent == FIRE)
            || (this == ELECTRIC && opponent == WATER);
    }
}


// interface that defines healing behavior
interface Healable {
    int heal(int amount);
}


// interface that defines defending behavior
interface Defendable {
    void defend();
}


// abstract parent class containing shared pokemon attributes and behavior
// implements abstraction and encapsulation
abstract class Pokemon implements Healable, Defendable {

    private final String name;
    private final Type type;
    private final int maxHP;
    private final int attackPoints;
    private final int speed;

    private int hp;
    private boolean defending;

    // constructor initializes the attributes inherited by each pokemon
    public Pokemon(String name, Type type, int hp,
                   int attackPoints, int speed) {

        this.name = name;
        this.type = type;
        this.maxHP = hp;
        this.hp = hp;
        this.attackPoints = attackPoints;
        this.speed = speed;
    }

    // getters provide controlled access to private attributes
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

    public int getSpeed() {
        return speed;
    }

    public int getAttackPoints() {
        return attackPoints;
    }

    // checks whether the pokemon still has health remaining
    public boolean isAlive() {
        return hp > 0;
    }

    // reduces the pokemon's health when receiving damage
    public int takeDamage(int damage) {

        // defending reduces incoming damage by approximately half
        if (defending) {
            damage = (damage + 1) / 2;
        }

        int lost = Math.min(hp, Math.max(0, damage)); // prevents negative health
        hp -= lost;

        return lost;
    }

    // implements the healing behavior defined by the healable interface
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
    }

    // removes the defending effect at the end of each round
    public void resetDefense() {
        defending = false;
    }

    // returns a formatted string containing the pokemon's statistics
    public String stats() {
        return name + " | Type: " + type
            + " | HP: " + hp + "/" + maxHP
            + " | Attack: " + attackPoints
            + " | Speed: " + speed;
    }

    // abstract methods must be implemented by each subclass
    // allows each pokemon to have its own behavior through polymorphism
    public abstract String about();

    public abstract String sprite();

    public abstract AttackResult attack(Pokemon victim, Random random);

    // shared attack logic used by all pokemon subclasses
    // protected allows subclasses to access this method
    protected AttackResult useMove(String move, Pokemon victim,
                                   Random random) {

        int damage = Math.max(1, attackPoints + random.nextInt(7) - 3);
        boolean effective = type.strongAgainst(victim.getType());
        boolean critical = random.nextInt(10) == 0; // 10 percent chance

        // increases damage by 50 percent for type advantages
        if (effective) {
            damage = damage * 3 / 2;
        }

        // doubles damage if the attack is a critical hit
        if (critical) {
            damage *= 2;
        }

        boolean blocked = victim.defending;
        int lost = victim.takeDamage(damage);

        return new AttackResult(move, lost, effective, critical, blocked);
    }
}


// stores the results of an attack in a single object
// separates damage calculations from displaying battle messages
class AttackResult {

    final String move;
    final int damage;
    final boolean effective;
    final boolean critical;
    final boolean blocked;

    // initializes the information produced by an attack
    AttackResult(String move, int damage, boolean effective,
                 boolean critical, boolean blocked) {

        this.move = move;
        this.damage = damage;
        this.effective = effective;
        this.critical = critical;
        this.blocked = blocked;
    }
}


// bulbasaur subclass inherits attributes and methods from pokemon
class Bulbasaur extends Pokemon {

    // calls the parent constructor with bulbasaur's starting attributes
    public Bulbasaur() {
        super("Bulbasaur", Type.GRASS, 110, 18, 45);
    }

    // overrides the abstract description method
    @Override
    public String about() {
        return "Carries a seed on its back.";
    }

    // returns bulbasaur's ascii representation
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


// charmander subclass inherits attributes and methods from pokemon
class Charmander extends Pokemon {

    // initializes charmander using the parent constructor
    public Charmander() {
        super("Charmander", Type.FIRE, 90, 22, 65);
    }

    // returns charmander's unique description
    @Override
    public String about() {
        return "Has a flame on its tail.";
    }

    // returns charmander's ascii representation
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


// pikachu subclass inherits attributes and methods from pokemon
class Pikachu extends Pokemon {

    // initializes pikachu using the parent constructor
    public Pikachu() {
        super("Pikachu", Type.ELECTRIC, 80, 25, 90);
    }

    // returns pikachu's unique description
    @Override
    public String about() {
        return "Stores electricity in its cheeks.";
    }

    // returns pikachu's ascii representation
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


// squirtle subclass inherits attributes and methods from pokemon
class Squirtle extends Pokemon {

    // initializes squirtle using the parent constructor
    public Squirtle() {
        super("Squirtle", Type.WATER, 120, 16, 43);
    }

    // returns squirtle's unique description
    @Override
    public String about() {
        return "Uses its shell for protection.";
    }

    // returns squirtle's ascii representation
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
