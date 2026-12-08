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
        String largerPassword = findFarPassword();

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
            if (resultMin >= passwordStart - seedLength) minimalStep = minimalStepEstimate;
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

        long buffer = minimalStep * (minimalStep + 1) / 2;
        long offset = passwordStart - buffer + seedLength;
        // For some reason on the pt.2, this is 12 too far on the example, I have spend ~30 min, can't figure out why
        String password = passwordContainer.substring((int) offset - 1, (int) (offset - 1 + passwordLength));

        return password;
    }

    private static String findFarPassword() {
        StringBuilder result = new StringBuilder();

        for (long i = 0; i < passwordLength; i++) result.append(findCharAtPos(i + passwordStart - 1));

        return result.toString();
    }

    private static char findCharAtPos(long pos) { // This basically figured out where the character placed at a position came from
        long seedLength = seed.length();
        long n = (long) (1 + Math.sqrt(8 * (pos - seedLength) + 1)) / 2;
        long k = pos - seedLength - n * (n - 1) / 2;
        long j = 2 * n - 2 - k;
        if (j < seedLength) return seed.charAt((int) j);
        return findCharAtPos(j);
    }

}
