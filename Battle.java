import java.util.Random;
import java.util.Scanner;

// controls turn-based battles between two pokemon
public class Battle {

    private final Pokemon player;
    private final Pokemon enemy;
    private final Scanner input;
    private final Random random;

    private int playerPotions = 2;
    private int enemyPotions = 2;

    // defines the actions that consume a battle turn
    private enum Action {
        ATTACK, DEFEND, HEAL
    }

    // receives the objects needed to conduct a battle
    // demonstrates constructor injection
    public Battle(Pokemon player, Pokemon enemy,
                  Scanner input, Random random) {

        this.player = player;
        this.enemy = enemy;
        this.input = input;
        this.random = random;
    }

    // runs the battle and returns whether the player won
    public boolean play() {
        int round = 1;

        // continues while both pokemon have health remaining
        while (player.isAlive() && enemy.isAlive()) {

            ConsoleUI.clear();
            ConsoleUI.battleHeading(round);
            ConsoleUI.battlefield(player, enemy);
            ConsoleUI.actionMenu(player, playerPotions);

            int choice = ConsoleUI.readChoice(input, 4);

            // ends the battle if the player surrenders
            if (choice == 0) {
                ConsoleUI.message("You surrendered!", "91");
                return false;
            }

            // displays information without consuming a turn
            if (choice == 4) {
                ConsoleUI.information(player, enemy);
                ConsoleUI.pause(input);
                continue;
            }

            // prevents healing when no potions are available
            if (choice == 3 && playerPotions == 0) {
                ConsoleUI.message("You have no potions left!", "91");
                ConsoleUI.pause(input);
                continue;
            }

            // prevents wasting a potion when health is full
            if (choice == 3 && player.getHP() == player.getMaxHP()) {
                ConsoleUI.message("Your Pokemon has full HP!", "93");
                ConsoleUI.pause(input);
                continue;
            }

            Action playerAction = Action.values()[choice - 1];
            Action enemyAction = chooseEnemyAction();

            ConsoleUI.battleLog(round);

            resolveRound(playerAction, enemyAction);

            player.resetDefense(); // defense expires after the round
            enemy.resetDefense();

            round++;

            // pauses so the player can read the results of the round
            if (player.isAlive() && enemy.isAlive()) {
                ConsoleUI.pause(input);
            }
        }

        boolean won = player.isAlive();

        ConsoleUI.battleResult(won);
        ConsoleUI.battlefield(player, enemy);

        return won;
    }

    // determines which action the enemy will perform
    private Action chooseEnemyAction() {

        // gives the enemy a chance to heal when its health is low
        if (enemyPotions > 0
                && enemy.getHP() <= enemy.getMaxHP() / 3
                && random.nextBoolean()) {

            return Action.HEAL;
        }

        // attacks if an attack boost is already available
        if (enemy.hasAttackBoost()) {
            return Action.ATTACK;
        }

        // gives the enemy a 20 percent chance to defend
        if (random.nextInt(5) == 0) {
            return Action.DEFEND;
        }

        return Action.ATTACK;
    }

    // determines the order in which actions are performed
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

            // allows the faster pokemon to attack first
            if (playerFirst) {
                attack(player, enemy, true);

                // the enemy can only attack if it survives
                if (enemy.isAlive()) {
                    attack(enemy, player, false);
                }

            } else {
                attack(enemy, player, false);

                // the player can only attack if it survives
                if (player.isAlive()) {
                    attack(player, enemy, true);
                }
            }

        // handles rounds where only the player attacks
        } else if (playerAction == Action.ATTACK) {
            attack(player, enemy, true);

        // handles rounds where only the enemy attacks
        } else if (enemyAction == Action.ATTACK) {
            attack(enemy, player, false);
        }
    }

    // executes defending and healing actions
    private void prepare(Action action, Pokemon pokemon,
                         boolean isPlayer) {

        // activates defense and prepares an attack boost
        if (action == Action.DEFEND) {

            pokemon.defend();

            ConsoleUI.defendLog(pokemon, isPlayer);

        // restores health using a potion
        } else if (action == Action.HEAL) {

            int previousHP = pokemon.getHP();
            int restored = pokemon.heal(25);

            // removes a potion from the appropriate inventory
            if (isPlayer) {
                playerPotions--;
            } else {
                enemyPotions--;
            }

            ConsoleUI.healLog(
                pokemon, isPlayer, previousHP, restored
            );
        }

        ConsoleUI.delay();
    }

    // executes an attack using the pokemon's overridden attack method
    // demonstrates polymorphism because the actual pokemon type determines the move
    private void attack(Pokemon attacker, Pokemon victim,
                        boolean isPlayer) {

        AttackResult result = attacker.attack(victim, random);

        ConsoleUI.attackLog(attacker, victim, result, isPlayer);

        ConsoleUI.delay();
    }
}
