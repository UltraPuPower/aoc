import solutions.*;
import utils.UserIO;

public class Hub {

    /**
     * Hub method.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        int option;
        UserIO.init();

        do {
            option = UserIO.getIntFromUser(getMenu() + "\nPlease pick an option");
            executeOption(option);
        } while (option != 0);
    }

    /**get the user the main menu.
     * @return A string representing our menu
     */
    public static String getMenu() {
        return """
                ===============[Main menu]===============
                Pick a number ranging from 1-7 to pick the day you want
                Pick 0 to close the app
                """;
    }

    /**Executes the option given by the user.
     * @param i The option picked
     */
    private static void executeOption(int i) {
        switch (i) {
            case 0 -> IO.println("Closing application...");
            case 1 -> Day1.main();
            case 2 -> IO.println("\nThis one was done in assembly\nYou can find it in root/assembly\n");
            case 3 -> Day3.main();
            case 4 -> Day4.main();
            case 5 -> Day5.main();
            case 6 -> Day6.main();
            case 7 -> Day7.main();
            default -> IO.println("TBI");
        }
    }

}
