package ru.nsu.gorlova;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        String str = UParser.parse("U U' U2 U2 U' B U B");
        System.out.printf("%s%n",str.toString());
    }
}