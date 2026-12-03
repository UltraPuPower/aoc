package utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileIO {

    public static List<String> extractData(String fileAddress) {
        List<String> l = new ArrayList<>();
        try {
            BufferedReader bR = new BufferedReader(new FileReader(fileAddress));
            l = bR.lines().toList();
            bR.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return l;
    }

}
