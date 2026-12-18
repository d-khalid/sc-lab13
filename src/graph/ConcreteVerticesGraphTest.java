package graph;

import java.util.Map;

/**
 * Tests for {@link ConcreteVerticesGraph} and {@link Vertex}.
 * Runs all inherited {@link GraphInstanceTest} partitions plus implementation-specific
 * tests for {@code ConcreteVerticesGraph.toString()} and {@code Vertex}.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /**
     * Test ConcreteVerticesGraph.toString() on empty and populated graphs.
     */
    public void testGraphToString() {
        Graph<String> g = emptyInstance();
        assert "ConcreteVerticesGraph{}".equals(g.toString())
                : "Unexpected empty graph string: " + g.toString();

        g.set("A", "B", 5);
        g.set("A", "C", 3);
        String s = g.toString();
        assert s.contains("A -> [B(5), C(3)]") : "Missing vertex A edges in: " + s;
        assert s.contains("B -> []") : "Missing vertex B in: " + s;
    }

    /**
     * Test Vertex constructor, target mutation, defensive copy, toString(), and guards.
     */
    public void testVertex() {
        Vertex v = new Vertex("A");
        assert "A".equals(v.getLabel());
        assert v.getTargets().isEmpty();

        assert v.setTarget("B", 4) == 0;
        assert v.setTarget("B", 9) == 4;
        assert Map.of("B", 9).equals(v.getTargets());
        assert "A -> [B(9)]".equals(v.toString());

        assert v.setTarget("B", 0) == 9;
        assert v.getTargets().isEmpty();

        assertThrowsIAE(() -> new Vertex(null), "Null vertex label");
        assertThrowsIAE(() -> v.setTarget(null, 1), "Null target");
        assertThrowsIAE(() -> v.setTarget("B", -2), "Negative weight");
    }

    public static void main(String[] args) {
        checkAssertionsEnabled();
        ConcreteVerticesGraphTest suite = new ConcreteVerticesGraphTest();
        suite.runAllInstanceTests("ConcreteVerticesGraph");
        suite.testGraphToString();
        System.out.println("[PASS] ConcreteVerticesGraph :: testGraphToString");
        suite.testVertex();
        System.out.println("[PASS] ConcreteVerticesGraph :: testVertex");

        Graph<String> sample = suite.emptyInstance();
        sample.set("A", "B", 5);
        sample.set("A", "C", 3);
        System.out.println("Sample ConcreteVerticesGraph: " + sample);
        System.out.println("All ConcreteVerticesGraphTest partitions passed (8/8).");
    }
}
