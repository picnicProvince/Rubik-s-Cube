package ru.nsu.gorlova;

import org.junit.jupiter.api.Test;

public class MainTest {
    @Test
    void One() {
        Analyzer analyzer = new Analyzer();
        Report report = analyzer.analyze("F R U' R' U R U R2 F' R U R U' R' R U2 R' U' R U' R' L' U L R U' R' R F D", "D' F' R' R U R' L' U' L R U R' U R U2 R' R U R' U' R' F R2 U' R' U' R U R' F'");
        System.out.printf("%s%n",report.toString());
    }


    @Test
    void Two() {
        Analyzer analyzer = new Analyzer();
        Report report = analyzer.analyze("F R U' R' U R U R2 F' R U R U' R' F U R U' R' F' U' R' U R U B U' B' U' L' U' L U R U R' U' F' D' R B2 D L' F2", "F2 L D' B2 R' D F U R U' R' U' L' U L U B U B' U' R' U' R U F R U R' U' F' R U R' U' R' F R2 U' R' U' R U R' F'");
        System.out.printf("%s%n",report.toString());
    }


    @Test
    void Tree() {
        Analyzer analyzer = new Analyzer();
        Report report = analyzer.analyze("D U F' D2 L D U' F' U2 F2 R' B' L' U2 F L U D U2 L", "U B' D2 B2 R' L' D' F' U F B' U' B R U2 R2 U R L' U2 L R' U R F U' F' L' U' L2 U L' U2 F U F' L' U L F U F' U' F U R U' R' F' U' R U2 R' U' R U' R' R U R' U' R' F R2 U' R' U' R U R' F' U2 R U' R U R U R U' R' U' R2 U'");
        System.out.printf("%s%n",report.toString());
    }


    @Test
    void Four() {
        Analyzer analyzer = new Analyzer();
        Report report = analyzer.analyze("L' U2 R' L2 F U' R2 D2 F U2 R2 L R' L' D R2 U2 D L2 R", "D' B L F2 R R U R' F' U2 F R U R' L U' L' U R' U' R B' U' B L' U' L B' U' B F U2 F' U2 R U R' U R U2 R' F R U R' U' F' R U2 R' U' R U' R' U R U R' U' R' F R2 U' R' U' R U R' F' R U' R U R U R U' R' U' R2 U2 R U R' U' R' F R2 U' R' U' R U R' F'");
        System.out.printf("%s%n",report.toString());
    }


    @Test
    void Five() {
        Analyzer analyzer = new Analyzer();
        Report report = analyzer.analyze("U' F U' F2 R2 U' R L2 B2 F R' L2 R2 L2 B2 D2 L D F B2", "F D' R' D2 F' R U' B' U' B R U2 R' U F U' F' R' U' R U L' U' L U2 B' U' B F U F' U' L' U' L U F U R U' R' F' R U R' U R U2 R' U R U R' U' R' F R2 U' R' U' R U R' F' R2 U R U R' U' R' U' R' U R' U2 R U R' U' R' F R2 U' R' U' R U R' F'");
        System.out.printf("%s%n",report.toString());
    }
}
