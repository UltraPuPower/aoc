package solutions;

import utils.FileIO;

import java.util.List;

public class Day8 {

    private static String seed;
    private static long passwordStart;
    private static long passwordLength;

    public static void main() {

        String fileLocation = "resources/day8_input.txt";
//        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = FileIO.extractData(fileLocation);
        init(lines);
        String basePassword = findPassword();
        passwordStart += 100000000000000L;
        String largerPassword = findPassword();

        IO.println(String.format("""
                
                Found password: "%s"
                Found new password: "%s"
                """, basePassword, largerPassword));

    }

    private static void init(List<String> lines) {
        String seedLine = lines.get(0).split(": ")[1];
        String startLine = lines.get(1).split(": ")[1];
        String lengthLine = lines.get(2).split(": ")[1];

        seed = seedLine;
        passwordStart = Long.parseLong(startLine);
        passwordLength = Long.parseLong(lengthLine);
    }

    private static String findPassword() {
        long seedLength = seed.length();
        long neededLength = passwordStart + passwordLength - seedLength;
        long minimalStep = 0;
        long neededStep = 0;

        /* Sum of all numbers 1 to n is n(n+1)/2, the value of which is x
         * n(n+1) >= n^2, so 2x >= n^2
         * sqrt(2x) >= n, x is our needed length - the initial length
         */
        long minimalStepEstimate = (long) Math.ceil(Math.sqrt(2.0 * (passwordStart - seedLength)));

        while (minimalStep == 0) {
            long resultMin = minimalStepEstimate * (minimalStepEstimate + 1) / 2;
            if (resultMin >= passwordStart) minimalStep = minimalStepEstimate;
            minimalStepEstimate++;
        }

        long neededStepEstimate = minimalStep;

        while (neededStep == 0) {
            long resultNeed = neededStepEstimate * (neededStepEstimate + 1) / 2;
            if (resultNeed >= neededLength) neededStep = neededStepEstimate;
            neededStepEstimate++;
        }

        long startLength = neededStep * 2 - 1;
        StringBuilder passwordSequence = new StringBuilder(seed);

        for (int n = 1; n <= neededStep; n++) { // neededStep is actually way too big, but the break is what matters anyway
            if (passwordSequence.length() >= startLength) break;
            String sub = passwordSequence.substring(n - 1, 2 * n - 1);
            passwordSequence.append(new StringBuilder(sub).reverse());
        }

        String passwordCreator = passwordSequence.toString();

        long minimalStepLength = minimalStep * (minimalStep + 1) / 2;
        if (minimalStepLength > passwordStart) minimalStep--;

        StringBuilder passwordContainer = new StringBuilder();

        for (long n = minimalStep; n <= neededStep; n++) {
            String sub = passwordCreator.substring((int) n - 1, (int) (2 * n - 1));
            passwordContainer.append(new StringBuilder(sub).reverse());
        }

        long generatedLength = neededStep * (neededStep + 1) / 2;
        long offset = generatedLength - passwordStart;
//        String x = passwordContainer.toString();
        String password = passwordContainer.substring((int) offset, (int) (offset + passwordLength));

        return password;
    }

}
