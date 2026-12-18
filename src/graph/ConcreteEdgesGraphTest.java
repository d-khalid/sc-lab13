package graph;

/**
 * Tests for {@link ConcreteEdgesGraph} and {@link Edge}.
 * Runs all inherited {@link GraphInstanceTest} partitions plus implementation-specific
 * tests for {@code ConcreteEdgesGraph.toString()} and {@code Edge}.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /**
     * Test ConcreteEdgesGraph.toString() on empty and populated graphs.
     */
    public void testGraphToString() {
        Graph<String> g = emptyInstance();
        assert "ConcreteEdgesGraph{vertices=[], edges=[]}".equals(g.toString())
                : "Unexpected empty graph string: " + g.toString();

        g.set("A", "B", 5);
        g.set("B", "C", 2);
        String s = g.toString();
        assert s.contains("A -> B (5)") : "Missing edge A -> B (5) in: " + s;
        assert s.contains("B -> C (2)") : "Missing edge B -> C (2) in: " + s;
    }

    /**
     * Test Edge constructor, getters, toString(), and rep-invariant guards.
     */
    public void testEdge() {
        Edge e = new Edge("A", "B", 7);
        assert "A".equals(e.getSource());
        assert "B".equals(e.getTarget());
        assert e.getWeight() == 7;
        assert "A -> B (7)".equals(e.toString()) : "Unexpected Edge.toString(): " + e;

        assertThrowsIAE(() -> new Edge(null, "B", 1), "Null source");
        assertThrowsIAE(() -> new Edge("A", null, 1), "Null target");
        assertThrowsIAE(() -> new Edge("A", "B", 0), "Zero weight");
        assertThrowsIAE(() -> new Edge("A", "B", -3), "Negative weight");
    }

    public static void main(String[] args) {
        checkAssertionsEnabled();
        ConcreteEdgesGraphTest suite = new ConcreteEdgesGraphTest();
        suite.runAllInstanceTests("ConcreteEdgesGraph");
        suite.testGraphToString();
        System.out.println("[PASS] ConcreteEdgesGraph :: testGraphToString");
        suite.testEdge();
        System.out.println("[PASS] ConcreteEdgesGraph :: testEdge");

        Graph<String> sample = suite.emptyInstance();
        sample.set("A", "B", 5);
        sample.set("B", "C", 2);
        System.out.println("Sample ConcreteEdgesGraph: " + sample);
        System.out.println("All ConcreteEdgesGraphTest partitions passed (8/8).");
    }
}
