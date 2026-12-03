package utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Numbers {

    public static List<Integer> findAllDivisors(int num) {
        if (num == 0) return new ArrayList<>();

        List<Integer> divisors = new ArrayList<>();
        int barrier = (int) Math.sqrt(num);

        for (int i = 1; i <= barrier; i++) {
            if (num % i == 0) {
                divisors.add(i);
                if (i < barrier || (double) i != Math.sqrt(num)) { // if num = p * q, p < sqrt(num) < q, so num / p = q
                    divisors.add(num / i);
                }
            }
        }

        Collections.sort(divisors);
        return divisors;
    }

}
