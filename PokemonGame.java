import java.util.Random;
import java.util.Scanner;

// manages pokemon selection and the overall game session
public class PokemonGame {

    private final Scanner input = new Scanner(System.in);
    private final Random random = new Random();

    private int wins = 0;
    private int losses = 0;

    // creates an array containing all available pokemon
    // demonstrates polymorphism through the pokemon parent type
    private Pokemon[] createRoster() {
        return new Pokemon[] {
            new Bulbasaur(),
            new Charmander(),
            new Pikachu(),
            new Squirtle()
        };
    }

    // displays the main menu and creates battles
    public void menu() {

        // repeats until the player chooses to quit
        while (true) {
            Pokemon[] roster = createRoster(); // resets pokemon for each battle

            ConsoleUI.clear();
            ConsoleUI.selectionMenu(roster, wins, losses);

            int choice = ConsoleUI.readChoice(input, roster.length);

            // exits the game if the player chooses zero
            if (choice == 0) {
                break;
            }

            Pokemon player = roster[choice - 1];
            Pokemon enemy;

            // randomly selects a pokemon different from the player's pokemon
            do {
                enemy = roster[random.nextInt(roster.length)];
            } while (enemy == player);

            // creates a battle object using the selected pokemon
            Battle battle = new Battle(player, enemy, input, random);

            boolean won = battle.play(); // returns true if the player wins

            // updates the player's record after each battle
            if (won) {
                wins++;
            } else {
                losses++;
            }

            ConsoleUI.record(wins, losses);
            ConsoleUI.pause(input);
        }

        ConsoleUI.record(wins, losses);

        input.close(); // releases the scanner resource
    }
}
