package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of {@link Graph} using a set of vertices and a list of
 * immutable {@link Edge} objects.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction Function:
    //   AF(vertices, edges) = a weighted directed graph G = (V, E) where
    //     V = vertices, and
    //     E = { (e.getSource(), e.getTarget(), e.getWeight()) | e in edges }.
    //
    // Representation Invariant:
    //   - vertices != null && edges != null
    //   - No element of vertices is null.
    //   - No element of edges is null.
    //   - For every edge e in edges:
    //       vertices.contains(e.getSource()) && vertices.contains(e.getTarget())
    //       && e.getWeight() > 0.
    //   - No two edges in edges have the same (source, target) pair.
    //
    // Safety from Rep Exposure:
    //   - vertices and edges are private and final.
    //   - String labels and Edge objects are immutable.
    //   - vertices() returns Collections.unmodifiableSet(new HashSet<>(vertices)).
    //   - sources() and targets() return newly created unmodifiable maps.

    /**
     * Create an empty ConcreteEdgesGraph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /**
     * Verify the representation invariant.
     */
    private void checkRep() {
        assert vertices != null : "vertices set must not be null";
        assert edges != null : "edges list must not be null";
        for (String v : vertices) {
            assert v != null : "vertex label must not be null";
        }
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null : "edge must not be null";
            assert vertices.contains(e.getSource()) : "edge source must be in vertices";
            assert vertices.contains(e.getTarget()) : "edge target must be in vertices";
            assert e.getWeight() > 0 : "edge weight must be positive";
            String pairKey = e.getSource() + "\0" + e.getTarget();
            assert seenPairs.add(pairKey) : "duplicate edge detected: " + e;
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex label must not be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Edge weight must be nonnegative: " + weight);
        }

        int previousWeight = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previousWeight = e.getWeight();
                it.remove();
                break;
            }
        }

        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null || !vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        if (target == null) {
            return Collections.unmodifiableMap(result);
        }
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        if (source == null) {
            return Collections.unmodifiableMap(result);
        }
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        List<String> edgeStrings = new ArrayList<>();
        for (Edge e : edges) {
            edgeStrings.add(e.toString());
        }
        Collections.sort(edgeStrings);
        return "ConcreteEdgesGraph{vertices=" + sortedVertices + ", edges=" + edgeStrings + "}";
    }
}

/**
 * Immutable directed weighted edge for {@link ConcreteEdgesGraph}.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction Function:
    //   AF(source, target, weight) = a directed edge from `source` to `target`
    //   with positive integer weight `weight`.
    //
    // Representation Invariant:
    //   source != null && target != null && weight > 0
    //
    // Safety from Rep Exposure:
    //   All fields are private, final, and immutable (String and primitive int).

    /**
     * Construct an immutable directed weighted edge.
     *
     * @param source non-null source vertex label
     * @param target non-null target vertex label
     * @param weight positive integer weight
     * @throws IllegalArgumentException if source or target is null, or weight <= 0
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Edge source and target must not be null");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Edge weight must be positive: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null : "source must not be null";
        assert target != null : "target must not be null";
        assert weight > 0 : "weight must be positive";
    }

    /**
     * @return the source vertex label
     */
    public String getSource() {
        return source;
    }

    /**
     * @return the target vertex label
     */
    public String getTarget() {
        return target;
    }

    /**
     * @return the positive integer weight of this edge
     */
    public int getWeight() {
        return weight;
    }

    /**
     * @return string representation formatted as "source -> target (weight)"
     */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
