package solutions;

import utils.ListOperations;
import utils.UserIO;

import java.util.*;

public class Day1 {

    public static void main() {

        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = utils.FileIO.extractData(fileLocation);

        List<Integer> nums = lines.stream().map(Integer::parseInt).toList();
        List<Integer> sorted = ListOperations.frequencySort(nums);
        List<Integer> sortedRev = sorted.reversed();

        int highestProduct = sorted.get(0) * sorted.get(1) * sorted.get(2);
        int smallestProduct = sortedRev.get(0) * sortedRev.get(1) * sortedRev.get(2);

        IO.println(String.format("""
                
                The product of the 3 most frequent items is %d
                The product of the 3 least frequent items is %d
                """,
                smallestProduct, highestProduct));
    }

}
