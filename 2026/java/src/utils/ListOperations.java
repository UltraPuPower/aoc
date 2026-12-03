package utils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class ListOperations {

    public static <K> List<K> frequencySort(List<K> nums) {
        HashMap<K, Integer> freqMap = new HashMap<>();

        for (K i: nums) freqMap.put(i, freqMap.getOrDefault(i, 0) + 1);

        return nums.stream().sorted(Comparator.comparingInt(freqMap::get)).distinct().toList();
    }

}
