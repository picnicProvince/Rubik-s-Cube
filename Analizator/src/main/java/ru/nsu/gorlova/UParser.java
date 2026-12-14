package ru.nsu.gorlova;


public class UParser {
    public static String parse(String notation) {
        int counter = 0, index = -1;
        for (Character c : notation.toCharArray()) {
            index++;
            if (c.equals(' ')) continue;
            if (c.equals('U')) {
                counter++;
            }
            else if (c.equals('\'')) {
                counter += 2;
            }
            else if (c.equals('2')) {
                counter++;
            }
            else {
                break;
            }
        }
        counter = counter % 4;
        String mainString = notation.substring(index);
        if (counter == 0) {
            return mainString;
        }
        if (counter == 1) {
            return "U ".concat(mainString);
        }
        if (counter == 2) {
            return "U2 ".concat(mainString);
        }
        return "U' ".concat(mainString);
    }
}
