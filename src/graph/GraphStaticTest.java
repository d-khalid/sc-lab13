package graph;

import java.util.Collections;

/**
 * Tests for static methods of Graph.
 *
 * <p>Testing Strategy for {@code Graph.empty()}:
 * <ul>
 *   <li>Returns a non-null Graph instance whose {@code vertices()} set is empty.</li>
 *   <li>Returns distinct, independent mutable instances on repeated calls.</li>
 * </ul>
 */
public class GraphStaticTest {

    private static void checkAssertionsEnabled() {
        boolean assertsEnabled = false;
        assert assertsEnabled = true;
        if (!assertsEnabled) {
            throw new IllegalStateException("Run with -ea to enable Java assertions");
        }
    }

    /**
     * Test that Graph.empty() returns an empty graph with no vertices.
     */
    public static void testEmptyVerticesEmpty() {
        Graph<String> g = Graph.empty();
        assert g != null : "Graph.empty() must not return null";
        assert Collections.emptySet().equals(g.vertices())
                : "Expected new graph to have no vertices";
    }

    /**
     * Test that multiple calls to Graph.empty() return independent instances.
     */
    public static void testEmptyIndependentInstances() {
        Graph<String> g1 = Graph.empty();
        Graph<String> g2 = Graph.empty();
        g1.add("A");
        assert g1.vertices().contains("A") : "g1 should contain A";
        assert g2.vertices().isEmpty() : "g2 must remain empty and independent";
    }

    public static void main(String[] args) {
        checkAssertionsEnabled();
        testEmptyVerticesEmpty();
        System.out.println("[PASS] GraphStaticTest.testEmptyVerticesEmpty");
        testEmptyIndependentInstances();
        System.out.println("[PASS] GraphStaticTest.testEmptyIndependentInstances");
        System.out.println("All GraphStaticTest partitions passed (2/2).");
    }
}
