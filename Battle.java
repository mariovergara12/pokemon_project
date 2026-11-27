import java.util.Random;
import java.util.Scanner;

// manages turn-based combat between two pokemon
public class Battle {

    private final Pokemon player;
    private final Pokemon enemy;
    private final Scanner input;
    private final Random random;

    private int playerPotions = 2;
    private int enemyPotions = 2;

    // enum containing the possible actions during a battle
    private enum Action {
        ATTACK, DEFEND, HEAL
    }

    // constructor receives the objects required to conduct a battle
    // demonstrates constructor injection and working with abstractions
    public Battle(Pokemon player, Pokemon enemy,
                  Scanner input, Random random) {

        this.player = player;
        this.enemy = enemy;
        this.input = input;
        this.random = random;
    }

    // controls the main battle loop
    public void play() {
        int round = 1;

        // continues the battle while both pokemon are alive
        while (player.isAlive() && enemy.isAlive()) {

            ConsoleUI.clear();
            ConsoleUI.heading("ROUND " + round);
            ConsoleUI.battlefield(player, enemy);

            System.out.println("1) Attack");
            System.out.println("2) Defend");
            System.out.println("3) Heal (" + playerPotions + " left)");
            System.out.println("4) Information");
            System.out.println("0) Surrender");

            int choice = ConsoleUI.readChoice(input, 4);

            // ends the battle if the player surrenders
            if (choice == 0) {
                System.out.println("You surrendered!");
                return;
            }

            // displays pokemon information without consuming a turn
            if (choice == 4) {
                showInfo(player);
                showInfo(enemy);

                ConsoleUI.pause(input);

                continue;
            }

            // prevents healing when the player has no potions or full health
            if (choice == 3 && (playerPotions == 0
                    || player.getHP() == player.getMaxHP())) {

                System.out.println("Cannot use a potion right now.");

                ConsoleUI.pause(input);

                continue;
            }

            Action playerAction = Action.values()[choice - 1];
            Action enemyAction = chooseEnemyAction();

            System.out.println();

            resolveRound(playerAction, enemyAction); // executes both actions

            player.resetDefense(); // defense only lasts for one round
            enemy.resetDefense();

            round++;

            // pauses between rounds while both pokemon are alive
            if (player.isAlive() && enemy.isAlive()) {
                ConsoleUI.pause(input);
            }
        }

        // determines the winner after one pokemon faints
        ConsoleUI.heading(player.isAlive() ? "YOU WIN!" : "YOU LOSE!");

        ConsoleUI.battlefield(player, enemy);
    }

    // determines which action the enemy will perform
    private Action chooseEnemyAction() {

        // gives the enemy a chance to heal when its health is low
        if (enemyPotions > 0
                && enemy.getHP() <= enemy.getMaxHP() / 3
                && random.nextBoolean()) {

            return Action.HEAL;
        }

        // gives the enemy a 20 percent chance to defend
        if (random.nextInt(5) == 0) {
            return Action.DEFEND;
        }

        return Action.ATTACK; // attacks if no other action is selected
    }

    // determines the order in which both pokemon perform their actions
    private void resolveRound(Action playerAction, Action enemyAction) {

        // defense and healing take priority over regular attacks
        if (playerAction != Action.ATTACK) {
            prepare(playerAction, player, true);
        }

        if (enemyAction != Action.ATTACK) {
            prepare(enemyAction, enemy, false);
        }

        // determines attack order when both pokemon choose to attack
        if (playerAction == Action.ATTACK
                && enemyAction == Action.ATTACK) {

            boolean playerFirst = player.getSpeed() > enemy.getSpeed()
                || (player.getSpeed() == enemy.getSpeed()
                && random.nextBoolean()); // randomly breaks speed ties

            // allows the player to attack first if it is faster
            if (playerFirst) {
                attack(player, enemy, true);

                // the enemy can only respond if it survives
                if (enemy.isAlive()) {
                    attack(enemy, player, false);
                }

            } else {
                attack(enemy, player, false);

                // the player can only respond if it survives
                if (player.isAlive()) {
                    attack(player, enemy, true);
                }
            }

        // handles rounds where only the player chooses to attack
        } else if (playerAction == Action.ATTACK) {
            attack(player, enemy, true);

        // handles rounds where only the enemy chooses to attack
        } else if (enemyAction == Action.ATTACK) {
            attack(enemy, player, false);
        }
    }

    // executes healing and defending actions before attacks
    private void prepare(Action action, Pokemon pokemon,
                         boolean isPlayer) {

        String owner = isPlayer ? "Your " : "Enemy ";

        // activates the pokemon's defense for the current round
        if (action == Action.DEFEND) {

            pokemon.defend();

            System.out.println(owner + pokemon.getName()
                + " is defending!");

        // restores health and consumes one potion
        } else if (action == Action.HEAL) {

            int restored = pokemon.heal(25);

            // subtracts a potion from the appropriate pokemon
            if (isPlayer) {
                playerPotions--;
            } else {
                enemyPotions--;
            }

            System.out.println(owner + pokemon.getName()
                + " restored " + restored + " HP!");
        }
    }

    // executes an attack and displays the resulting information
    // demonstrates polymorphism by calling a subclass's attack method
    // executes an attack and displays its results using distinct colors
    private void attack(Pokemon attacker, Pokemon victim,
                        boolean isPlayer) {

        AttackResult result = attacker.attack(victim, random);

        String owner = isPlayer ? "[ YOU ] " : "[ ENEMY ] ";
        String target = isPlayer ? "Enemy " : "Your ";

        String actionColor = isPlayer ? "94" : "91";
        String targetColor = isPlayer ? "91" : "94";

        System.out.println("\n--------------------------------------");

        System.out.println(ConsoleUI.color(
            owner + attacker.getName().toUpperCase(), actionColor
        ));

        System.out.println(ConsoleUI.color(
            attacker.getName() + " used " + result.move + "!",
            actionColor
        ));

        // displays special attack effects
        if (result.effective) {
            System.out.println(ConsoleUI.color(
                "It's super effective!", "93"
            ));
        }

        if (result.critical) {
            System.out.println(ConsoleUI.color(
                "Critical hit!", "93"
            ));
        }

        if (result.blocked) {
            System.out.println(target + victim.getName()
                + " blocked some damage!");
        }

        System.out.println(ConsoleUI.color(
            target + victim.getName()
                + " lost " + result.damage + " HP.",
            targetColor
        ));
    }

    // displays the pokemon's statistics and unique description
    private void showInfo(Pokemon pokemon) {
        System.out.println("\n" + pokemon.stats());
        System.out.println(pokemon.about());
    }
}
