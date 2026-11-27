import java.util.Scanner;

// handles terminal output, formatting, and user input
// separates the user interface from the game logic
class ConsoleUI {

    private static final String RESET = "\033[0m";

    private static final String RED = "91";
    private static final String GREEN = "92";
    private static final String YELLOW = "93";
    private static final String BLUE = "94";
    private static final String GRAY = "90";

    private static final String BORDER =
        "------------------------------------------------------------";

    private static final String ENEMY_INDENT =
        "                          ";

    private static final boolean ANSI = System.console() != null
        && !"dumb".equals(System.getenv("TERM"));

    // clears the terminal if ansi codes are supported
    static void clear() {
        if (ANSI) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        }
    }

    // applies an ansi color to a string
    static String color(String text, String code) {
        return ANSI ? "\033[" + code + "m" + text + RESET : text;
    }

    // prints a colored message
    static void message(String text, String code) {
        System.out.println(color(text, code));
    }

    // returns the color associated with a pokemon's type
    private static String typeColor(Type type) {
        switch (type) {
            case GRASS:
                return GREEN;

            case FIRE:
                return RED;

            case ELECTRIC:
                return YELLOW;

            case WATER:
                return BLUE;

            default:
                return "37";
        }
    }

    // displays a section heading
    static void heading(String title) {
        System.out.println();
        message(title, YELLOW);
        message(BORDER, GRAY);
    }

    // displays the player's current record
    static void record(int wins, int losses) {
        System.out.println(
            color("Wins: " + wins, GREEN)
            + " | "
            + color("Losses: " + losses, RED)
        );
    }

    // displays the available pokemon and their starting statistics
    static void selectionMenu(Pokemon[] roster, int wins, int losses) {

        heading("POKEMON BATTLE");
        record(wins, losses);

        System.out.println("\nChoose your Pokemon:\n");

        // displays each pokemon using its inherited getter methods
        for (int index = 0; index < roster.length; index++) {
            Pokemon pokemon = roster[index];

            String name = String.format("%-12s", pokemon.getName());

            System.out.println(
                "[" + (index + 1) + "] "
                + color(name, typeColor(pokemon.getType()))
                + " HP: " + pokemon.getMaxHP()
                + "  ATK: " + pokemon.getAttackPoints()
                + "  SPD: " + pokemon.getSpeed()
            );
        }

        System.out.println("\n[0] Quit");
    }

    // displays the current battle round
    static void battleHeading(int round) {
        heading(String.format(
            "POKEMON BATTLE                               ROUND %02d",
            round
        ));
    }

    // creates a health bar based on remaining health
    private static String healthBar(Pokemon pokemon) {

        double percentage = (double) pokemon.getHP()
            / pokemon.getMaxHP();

        int filled = (int) Math.ceil(20 * percentage);

        StringBuilder bar = new StringBuilder();

        // creates a health bar containing twenty characters
        for (int index = 0; index < 20; index++) {
            bar.append(index < filled ? '#' : '-');
        }

        String barColor;

        // changes the health bar color based on remaining health
        if (percentage > 0.5) {
            barColor = GREEN;
        } else if (percentage > 0.25) {
            barColor = YELLOW;
        } else {
            barColor = RED;
        }

        return "[" + color(bar.toString(), barColor) + "]";
    }

    // displays a pokemon's name, sprite, and health
    private static void health(String owner, Pokemon pokemon,
                               String indent, boolean isPlayer) {

        String ownerColor = isPlayer ? BLUE : RED;
        String pokemonColor = typeColor(pokemon.getType());

        System.out.println(
            indent
            + color(owner + " | " + pokemon.getName(), ownerColor)
            + " "
            + color("[" + pokemon.getType() + "]", pokemonColor)
        );

        System.out.println();

        // displays each line of the pokemon's ascii sprite
        for (String line : pokemon.sprite().split("\n")) {
            System.out.println(indent + color(line, pokemonColor));
        }

        System.out.println();

        System.out.println(
            indent + "HP " + healthBar(pokemon)
            + " " + pokemon.getHP()
            + "/" + pokemon.getMaxHP()
        );

        // indicates that the next attack will receive a damage boost
        if (pokemon.hasAttackBoost()) {
            System.out.println(
                indent + color("ATK +25% ready", YELLOW)
            );
        }
    }

    // positions the enemy on the right and the player on the left
    static void battlefield(Pokemon player, Pokemon enemy) {

        System.out.println();

        health("ENEMY", enemy, ENEMY_INDENT, false);

        System.out.println("\n\n"); // separates both pokemon visually

        health("YOU", player, "", true);

        System.out.println();
    }

    // displays the available actions in two columns
    static void actionMenu(Pokemon player, int potions) {

        heading("CHOOSE ACTION");

        System.out.printf("%-30s%s%n",
            "[1] Attack", "[2] Defend");

        System.out.printf("%-30s%s%n",
            "[3] Heal (" + potions + "/2)", "[4] Info");

        System.out.println(color("[0] Surrender", RED));
    }

    // displays the heading for the current round's results
    static void battleLog(int round) {
        heading("ROUND " + round + " - RESULTS");
    }

    // identifies which pokemon is performing an action
    private static void actionHeading(Pokemon pokemon,
                                      boolean isPlayer) {

        String owner = isPlayer ? "YOU" : "ENEMY";
        String ownerColor = isPlayer ? BLUE : RED;

        System.out.println();

        message(
            owner + " | " + pokemon.getName(),
            ownerColor
        );
    }

    // displays the outcome of an attack
    static void attackLog(Pokemon attacker, Pokemon victim,
                          AttackResult result, boolean isPlayer) {

        actionHeading(attacker, isPlayer);

        String targetColor = isPlayer ? RED : BLUE;

        System.out.println("  Used " + result.move + "!");

        // displays additional effects only when they occur
        if (result.effective) {
            message("  Super effective!", YELLOW);
        }

        if (result.critical) {
            message("  Critical hit!", YELLOW);
        }

        if (result.boosted) {
            message("  Attack boosted!", YELLOW);
        }

        if (result.blocked) {
            message("  Damage reduced by defense.", GRAY);
        }

        // combines damage and health changes into one message
        message(
            "  " + victim.getName()
            + ": " + result.previousHP
            + " -> " + result.remainingHP
            + " HP (-" + result.damage + ")",
            targetColor
        );

        // indicates when a pokemon has fainted
        if (!victim.isAlive()) {
            message("  " + victim.getName() + " fainted!", YELLOW);
        }
    }

    // displays the outcome of a defending action
    static void defendLog(Pokemon pokemon, boolean isPlayer) {

        actionHeading(pokemon, isPlayer);

        System.out.println("  Defended!");

        message(
            "  DMG -50% | Next ATK +25%",
            YELLOW
        );
    }

    // displays the outcome of a healing action
    static void healLog(Pokemon pokemon, boolean isPlayer,
                        int previousHP, int restored) {

        actionHeading(pokemon, isPlayer);

        System.out.println("  Used a potion!");

        message(
            "  HP: " + previousHP
            + " -> " + pokemon.getHP()
            + " (+" + restored + ")",
            GREEN
        );
    }

    // displays detailed pokemon information
    static void information(Pokemon player, Pokemon enemy) {

        heading("POKEMON INFORMATION");

        actionHeading(player, true);

        System.out.println(player.stats());
        System.out.println(player.about());

        actionHeading(enemy, false);

        System.out.println(enemy.stats());
        System.out.println(enemy.about());
    }

    // displays the final outcome of a battle
    static void battleResult(boolean won) {

        System.out.println();

        message(BORDER, GRAY);

        // displays the appropriate result
        if (won) {
            message("                       YOU WIN!", GREEN);
        } else {
            message("                       YOU LOSE!", RED);
        }

        message(BORDER, GRAY);
    }

    // reads and validates numerical input
    static int readChoice(Scanner input, int maximum) {

        // repeats until a valid option is entered
        while (true) {

            System.out.print("\nChoose: ");

            // exits safely if no more input is available
            if (!input.hasNextLine()) {
                return 0;
            }

            String line = input.nextLine();

            // removes surrounding whitespace and invisible characters
            line = line.replaceAll(
                "^[\\p{javaWhitespace}\\p{Z}\\u200B\\uFEFF]+"
                + "|[\\p{javaWhitespace}\\p{Z}\\u200B\\uFEFF]+$",
                ""
            );

            // attempts to convert the input into an integer
            try {
                int choice = Integer.parseInt(line);

                // checks if the selected option is valid
                if (choice >= 0 && choice <= maximum) {
                    return choice;
                }

            } catch (NumberFormatException ignored) {
                // invalid input is handled below
            }

            message(
                "Enter a number from 0 to " + maximum + ".",
                RED
            );
        }
    }

    // adds a short delay between battle actions
    static void delay() {

        // skips delays when running outside a terminal
        if (!ANSI) {
            return;
        }

        try {
            System.out.flush();
            Thread.sleep(300);

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    // waits for the player before continuing
    static void pause(Scanner input) {

        System.out.print(
            "\n" + color("Press Enter to continue...", GRAY)
        );

        if (input.hasNextLine()) {
            input.nextLine();
        }
    }
}
