package graph;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for instance methods of Graph&lt;String&gt;.
 * Subclasses override {@link #emptyInstance()} to test a specific implementation.
 *
 * <p>Testing Strategy:
 * <ul>
 *   <li><b>1. Creating new graph:</b> empty graph has empty vertices(), sources(), targets().</li>
 *   <li><b>2. Adding vertices:</b> add single and multiple distinct vertices; returns true.</li>
 *   <li><b>3. Preventing duplicates:</b> adding an existing vertex returns false and leaves graph unchanged.</li>
 *   <li><b>4. Removing vertices:</b> remove absent vertex (false), remove isolated vertex (true),
 *       remove vertex with incoming and outgoing edges (removes all incident edges).</li>
 *   <li><b>5. Adding, updating, and deleting edges:</b>
 *       add edge between existing vertices (returns 0);
 *       add edge with new vertices (auto-adds vertices, returns 0);
 *       add self-loop;
 *       update existing edge weight (returns previous weight);
 *       delete existing edge with weight 0 (returns previous weight, keeps vertices);
 *       delete nonexistent edge with weight 0 (returns 0, does not add missing vertices);
 *       invalid negative weight throws IllegalArgumentException.</li>
 *   <li><b>6. Checking vertices list:</b> reflects additions/removals and prevents rep exposure.</li>
 *   <li><b>7. Checking edge sources and targets:</b> vertices with 0, 1, and multiple
 *       incoming/outgoing edges, including self-loops and absent vertices.</li>
 * </ul>
 */
public abstract class GraphInstanceTest {

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    protected static void checkAssertionsEnabled() {
        boolean assertsEnabled = false;
        assert assertsEnabled = true;
        if (!assertsEnabled) {
            throw new IllegalStateException("Run with -ea to enable Java assertions");
        }
    }

    protected static void assertThrowsIAE(Runnable action, String description) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException for: " + description);
        } catch (IllegalArgumentException expected) {
            // Expected
        }
    }

    /** 1. Creating new graph */
    public void testInitialVerticesEmpty() {
        Graph<String> g = emptyInstance();
        assert Collections.emptySet().equals(g.vertices())
                : "Expected new graph to have no vertices";
        assert g.sources("A").isEmpty() : "Expected no sources in empty graph";
        assert g.targets("A").isEmpty() : "Expected no targets in empty graph";
    }

    /** 2 & 3. Adding vertices and preventing duplicates */
    public void testAddVerticesAndPreventDuplicates() {
        Graph<String> g = emptyInstance();
        assert g.add("A") : "Adding new vertex A should return true";
        assert g.add("B") : "Adding new vertex B should return true";
        assert !g.add("A") : "Adding duplicate vertex A should return false";
        assert Set.of("A", "B").equals(g.vertices()) : "Expected vertices {A, B}";
        assertThrowsIAE(() -> g.add(null), "Null vertex label");
    }

    /** 4. Removing vertices and incident edges */
    public void testRemoveVertices() {
        Graph<String> g = emptyInstance();
        assert !g.remove("X") : "Removing absent vertex should return false";

        g.set("A", "B", 5);
        g.set("B", "C", 3);
        g.set("A", "C", 2);

        assert g.remove("B") : "Removing existing vertex B should return true";
        assert !g.remove("B") : "Removing B again should return false";
        assert Set.of("A", "C").equals(g.vertices()) : "Only A and C should remain";
        assert Map.of("C", 2).equals(g.targets("A")) : "Edge A->B should be removed";
        assert Map.of("A", 2).equals(g.sources("C")) : "Edge B->C should be removed";
        assert g.sources("B").isEmpty() && g.targets("B").isEmpty();
    }

    /** 5. Adding, updating, and deleting edges */
    public void testSetEdgesAddUpdateDelete() {
        Graph<String> g = emptyInstance();

        // Add edge with auto-created vertices
        assert g.set("A", "B", 10) == 0 : "New edge should return previous weight 0";
        assert Set.of("A", "B").equals(g.vertices()) : "set() with positive weight must add vertices";

        // Update existing edge
        assert g.set("A", "B", 25) == 10 : "Updating edge should return old weight 10";
        assert g.targets("A").get("B") == 25 : "Updated weight should be 25";

        // Self-loop
        assert g.set("A", "A", 4) == 0 : "Self-loop should be allowed";
        assert g.targets("A").get("A") == 4;
        assert g.sources("A").get("A") == 4;

        // Delete existing edge with weight 0
        assert g.set("A", "B", 0) == 25 : "Deleting edge should return old weight 25";
        assert !g.targets("A").containsKey("B") : "Deleted edge must not appear in targets";
        assert Set.of("A", "B").equals(g.vertices()) : "Deleting edge must keep vertices";

        // Delete nonexistent edge with weight 0 must NOT add missing vertices
        assert g.set("C", "D", 0) == 0 : "Deleting absent edge should return 0";
        assert Set.of("A", "B").equals(g.vertices()) : "Weight 0 must not add new vertices";

        // Invalid arguments
        assertThrowsIAE(() -> g.set("A", "B", -1), "Negative weight");
        assertThrowsIAE(() -> g.set(null, "B", 1), "Null source");
        assertThrowsIAE(() -> g.set("A", null, 1), "Null target");
    }

    /** 6. Checking vertices list and rep-exposure protection */
    public void testVerticesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> verts = g.vertices();
        try {
            verts.add("HACKED");
            throw new AssertionError("vertices() should not allow external mutation");
        } catch (UnsupportedOperationException expected) {
            // Expected
        }
        assert Set.of("A").equals(g.vertices()) : "Internal vertices set must stay intact";
    }

    /** 7. Checking edge sources and targets */
    public void testSourcesAndTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 2);
        g.set("B", "C", 7);
        g.set("C", "D", 4);
        g.set("C", "A", 9);

        assert Map.of("A", 2, "B", 7).equals(g.sources("C"))
                : "Expected sources of C to be {A=2, B=7}";
        assert Map.of("D", 4, "A", 9).equals(g.targets("C"))
                : "Expected targets of C to be {D=4, A=9}";
        assert g.sources("A").equals(Map.of("C", 9));
        assert g.targets("D").isEmpty();
        assert g.sources("MISSING").isEmpty();
        assert g.targets("MISSING").isEmpty();
    }

    /** Run all shared Graph&lt;String&gt; instance test partitions. */
    public void runAllInstanceTests(String implName) {
        testInitialVerticesEmpty();
        System.out.println("[PASS] " + implName + " :: testInitialVerticesEmpty");
        testAddVerticesAndPreventDuplicates();
        System.out.println("[PASS] " + implName + " :: testAddVerticesAndPreventDuplicates");
        testRemoveVertices();
        System.out.println("[PASS] " + implName + " :: testRemoveVertices");
        testSetEdgesAddUpdateDelete();
        System.out.println("[PASS] " + implName + " :: testSetEdgesAddUpdateDelete");
        testVerticesUnmodifiable();
        System.out.println("[PASS] " + implName + " :: testVerticesUnmodifiable");
        testSourcesAndTargets();
        System.out.println("[PASS] " + implName + " :: testSourcesAndTargets");
    }
}
