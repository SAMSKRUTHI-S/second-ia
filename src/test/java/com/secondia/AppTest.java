package com.secondia;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AppTest {
    private final App app = new App();
    @Test void testCircle() { assertEquals(Math.PI * 25, app.circle(5), 0.001); }
    @Test void testSquare() { assertEquals(16.0, app.square(4), 0.001); }
    @Test void circleRejectsNegativeRadius() { assertThrows(IllegalArgumentException.class, () -> app.circle(-1)); }
    @Test void squareRejectsNegativeSide() { assertThrows(IllegalArgumentException.class, () -> app.square(-1)); }
}