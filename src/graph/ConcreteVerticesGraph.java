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
 * An implementation of {@link Graph} using a list of mutable {@link Vertex}
 * objects, each storing its own outgoing weighted edges.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction Function:
    //   AF(vertices) = a weighted directed graph G = (V, E) where
    //     V = { v.getLabel() | v in vertices }, and
    //     E = { (v.getLabel(), t, w) | v in vertices, (t, w) in v.getTargets() }.
    //
    // Representation Invariant:
    //   - vertices != null
    //   - No element of vertices is null.
    //   - All Vertex objects in vertices have distinct non-null labels.
    //   - For every Vertex v in vertices and every entry (t, w) in v.getTargets():
    //       t is the label of some Vertex in vertices, and w > 0.
    //
    // Safety from Rep Exposure:
    //   - vertices is private and final; Vertex references are never returned to clients.
    //   - vertices() returns an unmodifiable Set of immutable String labels.
    //   - sources() and targets() return newly created unmodifiable maps.

    /**
     * Create an empty ConcreteVerticesGraph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Verify the representation invariant.
     */
    private void checkRep() {
        assert vertices != null : "vertices list must not be null";
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "vertex object must not be null";
            assert labels.add(v.getLabel()) : "duplicate vertex label: " + v.getLabel();
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> entry : v.getTargets().entrySet()) {
                assert labels.contains(entry.getKey())
                        : "target vertex not in graph: " + entry.getKey();
                assert entry.getValue() != null && entry.getValue() > 0
                        : "edge weight must be positive";
            }
        }
    }

    private Vertex findVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex label must not be null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Edge weight must be nonnegative: " + weight);
        }

        Vertex srcVertex = findVertex(source);
        Vertex tgtVertex = findVertex(target);

        if (weight == 0) {
            if (srcVertex == null || tgtVertex == null) {
                return 0;
            }
            int prev = srcVertex.setTarget(target, 0);
            checkRep();
            return prev;
        }

        if (srcVertex == null) {
            srcVertex = new Vertex(source);
            vertices.add(srcVertex);
        }
        if (tgtVertex == null && !source.equals(target)) {
            vertices.add(new Vertex(target));
        }

        int prev = srcVertex.setTarget(target, weight);
        checkRep();
        return prev;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null) {
            return false;
        }
        boolean removed = false;
        Iterator<Vertex> it = vertices.iterator();
        while (it.hasNext()) {
            Vertex v = it.next();
            if (v.getLabel().equals(vertex)) {
                it.remove();
                removed = true;
            } else {
                v.removeTarget(vertex);
            }
        }
        checkRep();
        return removed;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        if (target == null) {
            return Collections.unmodifiableMap(result);
        }
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        if (source == null) {
            return Collections.emptyMap();
        }
        Vertex v = findVertex(source);
        if (v == null) {
            return Collections.emptyMap();
        }
        return v.getTargets();
    }

    @Override
    public String toString() {
        List<String> vertexStrings = new ArrayList<>();
        for (Vertex v : vertices) {
            vertexStrings.add(v.toString());
        }
        Collections.sort(vertexStrings);
        return "ConcreteVerticesGraph{" + String.join("; ", vertexStrings) + "}";
    }
}

/**
 * Mutable vertex helper class for {@link ConcreteVerticesGraph}, storing a
 * vertex label and its outgoing weighted edges.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction Function:
    //   AF(label, targets) = a vertex named `label` with outgoing directed edges
    //   from `label` to each key t in targets with positive weight targets.get(t).
    //
    // Representation Invariant:
    //   - label != null && targets != null
    //   - No key in targets is null.
    //   - Every value in targets is non-null and strictly positive (> 0).
    //
    // Safety from Rep Exposure:
    //   - label is private, final, and immutable (String).
    //   - targets is private and final; getTargets() returns an unmodifiable defensive copy.

    /**
     * Construct a Vertex with the given non-null label and no outgoing edges.
     *
     * @param label non-null vertex label
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("Vertex label must not be null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null : "label must not be null";
        assert targets != null : "targets map must not be null";
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null : "target key must not be null";
            assert entry.getValue() != null && entry.getValue() > 0
                    : "target weight must be positive";
        }
    }

    /**
     * @return the label of this vertex
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return an unmodifiable copy of outgoing edges (target -> weight)
     */
    public Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(new HashMap<>(targets));
    }

    /**
     * Add, update, or remove an outgoing edge from this vertex.
     *
     * @param target non-null target vertex label
     * @param weight nonnegative edge weight (0 removes the edge)
     * @return previous weight, or 0 if no edge existed
     * @throws IllegalArgumentException if target is null or weight < 0
     */
    public int setTarget(String target, int weight) {
        if (target == null) {
            throw new IllegalArgumentException("Target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Weight must be nonnegative: " + weight);
        }
        Integer prev = (weight == 0) ? targets.remove(target) : targets.put(target, weight);
        checkRep();
        return (prev == null) ? 0 : prev;
    }

    /**
     * Remove any outgoing edge to the specified target.
     *
     * @param target target vertex label
     * @return previous weight, or 0 if no such edge existed
     */
    public int removeTarget(String target) {
        Integer prev = targets.remove(target);
        checkRep();
        return (prev == null) ? 0 : prev;
    }

    @Override
    public String toString() {
        List<String> edges = new ArrayList<>();
        List<String> keys = new ArrayList<>(targets.keySet());
        Collections.sort(keys);
        for (String t : keys) {
            edges.add(t + "(" + targets.get(t) + ")");
        }
        return label + " -> [" + String.join(", ", edges) + "]";
    }
}
