import java.util.Random;
import java.util.Scanner;

// manages the main menu and creates new battles
public class PokemonGame {

    private final Scanner input = new Scanner(System.in);
    private final Random random = new Random();

    // creates an array containing all available pokemon
    // polymorphism allows different subclasses to be stored as pokemon objects
    private Pokemon[] createRoster() {
        return new Pokemon[] {
            new Bulbasaur(),
            new Charmander(),
            new Pikachu(),
            new Squirtle()
        };
    }

    // displays the main menu and handles pokemon selection
    public void menu() {

        // continues displaying the menu until the player quits
        while (true) {
            Pokemon[] roster = createRoster(); // creates fresh pokemon for each battle

            ConsoleUI.clear();
            ConsoleUI.heading("POKEMON BATTLE");

            // displays all available pokemon in the selection menu
            for (int index = 0; index < roster.length; index++) {
                Pokemon pokemon = roster[index];

                System.out.println((index + 1) + ") "
                    + pokemon.getName()
                    + " [" + pokemon.getType() + "]");
            }

            System.out.println("0) Quit");

            int choice = ConsoleUI.readChoice(input, roster.length);

            // exits the game if the player selects zero
            if (choice == 0) {
                break;
            }

            Pokemon player = roster[choice - 1]; // converts menu choice to array index
            Pokemon enemy;

            // randomly selects an enemy until it is different from the player
            do {
                enemy = roster[random.nextInt(roster.length)];
            } while (enemy.getName().equals(player.getName()));

            // creates a battle object and passes the required dependencies
            Battle battle = new Battle(player, enemy, input, random);

            battle.play(); // starts the battle

            ConsoleUI.pause(input);
        }

        input.close(); // releases the scanner resource
    }
}


// handles terminal formatting and user input
// separates display functionality from game logic
// demonstrates the single responsibility principle
class ConsoleUI {

    private static final boolean ANSI = System.console() != null
        && !"dumb".equals(System.getenv("TERM"));

    // clears the terminal if ansi escape codes are supported
    static void clear() {

        if (ANSI) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        }
    }

    // applies a color to a string using ansi escape codes
    static String color(String text, String code) {
        return ANSI
            ? "\033[" + code + "m" + text + "\033[0m"
            : text;
    }

    // displays a formatted heading
    static void heading(String title) {
        System.out.println("\n+--------------------------------------+");
        System.out.println("  " + color(title, "1;33"));
        System.out.println("+--------------------------------------+");
    }

    // displays a pokemon's name, type, sprite, and health bar
    static void health(String owner, Pokemon pokemon) {

        int filled = (int) Math.ceil(
            20.0 * pokemon.getHP() / pokemon.getMaxHP()
        ); // calculates how much of the health bar should be filled

        StringBuilder bar = new StringBuilder();

        // constructs a health bar containing twenty characters
        for (int index = 0; index < 20; index++) {
            bar.append(index < filled ? '#' : '-');
        }

        String code;

        // determines the health bar color based on remaining health
        if (filled > 10) {
            code = "32"; // green
        } else if (filled > 5) {
            code = "33"; // yellow
        } else {
            code = "31"; // red
        }

        System.out.println(owner + ": " + pokemon.getName()
            + " [" + pokemon.getType() + "]");

        System.out.println(pokemon.sprite());

        System.out.println("HP [" + color(bar.toString(), code) + "] "
            + pokemon.getHP() + "/" + pokemon.getMaxHP());
    }

    // displays both pokemon with spacing between them
    static void battlefield(Pokemon player, Pokemon enemy) {

        health("ENEMY", enemy);

        System.out.println("\n\n"); // adds space between the pokemon

        health("YOU", player);

        System.out.println();
    }

    // reads and validates numerical input from the player
    static int readChoice(Scanner input, int maximum) {

        // continues requesting input until a valid choice is entered
        while (true) {
            System.out.print("Choose: ");

            // safely exits if there is no more input
            if (!input.hasNextLine()) {
                return 0;
            }

            // attempts to convert the user's input into an integer
            try {
                int choice = Integer.parseInt(input.nextLine().trim());

                if (choice >= 0 && choice <= maximum) {
                    return choice;
                }

            } catch (NumberFormatException ignored) {
                // handles input that cannot be converted into an integer
            }

            System.out.println("Invalid input. Try again.");
        }
    }

    // pauses the game so the player can read battle messages
    static void pause(Scanner input) {
        System.out.print("\nPress Enter to continue...");

        if (input.hasNextLine()) {
            input.nextLine();
        }
    }
}
