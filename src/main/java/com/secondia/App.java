package com.secondia;
public class App {
    public double circle(double radius) {
        if (radius < 0) throw new IllegalArgumentException("Radius cannot be negative");
        return Math.PI * radius * radius;
    }
    public double square(double side) {
        if (side < 0) throw new IllegalArgumentException("Side cannot be negative");
        return side * side;
    }
    public static void main(String[] args) {
        App app = new App();
        System.out.printf("Secondia - Circle area: %.2f%n", app.circle(5));
        System.out.printf("Secondia - Square area: %.2f%n", app.square(4));
    }
}