package utils;

import java.util.Scanner;

public class UserIO {


    private static Scanner ioInstance;

    public static void init() {
        ioInstance = new Scanner(System.in);
    }

    /**Get an int from our user.
     * @param message The prompt for our user
     * @return The given int
     */
    public static int getIntFromUser(String message) {
        IO.print(message + "\nPlease provide an integer: ");
        int i = ioInstance.nextInt();
        ioInstance.nextLine();
        return i;
    }

    /**Get a string from our user.
     * @param message The prompt for our user
     * @return The given string
     */
    public static String getStringFromUser(String message) {
        IO.print(message + "\nPlease provide a string: ");
        return ioInstance.nextLine();
    }

}
