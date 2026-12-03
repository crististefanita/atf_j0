package atf.governance.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Deterministic cycle and reachability mechanisms; node identities and admission policy remain caller-owned. */
public final class DirectedGraphs {
    private DirectedGraphs() { }

    public static <N> List<List<N>> cycles(Map<N, ? extends Collection<N>> graph) {
        var admitted = admit(graph);
        var cycles = new ArrayList<List<N>>();
        for (N root : admitted.keySet()) visit(root, admitted, new LinkedHashSet<>(), cycles);
        return List.copyOf(cycles);
    }

    public static <N> Set<N> reachable(Map<N, ? extends Collection<N>> graph, Collection<N> starts) {
        var admitted = admit(graph);
        if (starts == null || starts.isEmpty() || !admitted.keySet().containsAll(starts))
            throw new IllegalArgumentException("GOV-GRAPH-START: select nonempty admitted start nodes");
        var found = new LinkedHashSet<N>();
        var pending = new ArrayList<N>(starts);
        for (int index = 0; index < pending.size(); index++) {
            N node = pending.get(index);
            if (found.add(node)) pending.addAll(admitted.get(node));
        }
        return java.util.Collections.unmodifiableSet(found);
    }

    private static <N> Map<N, List<N>> admit(Map<N, ? extends Collection<N>> graph) {
        if (graph == null || graph.isEmpty()) throw new IllegalArgumentException("GOV-GRAPH-EMPTY: declare a nonempty graph");
        var admitted = new LinkedHashMap<N, List<N>>();
        for (var entry : graph.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().stream().anyMatch(java.util.Objects::isNull))
                throw new IllegalArgumentException("GOV-GRAPH-NODE: null nodes or edges are not admitted");
            if (!graph.keySet().containsAll(entry.getValue()))
                throw new IllegalArgumentException("GOV-GRAPH-EDGE: every edge must reference an admitted node");
            admitted.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return admitted;
    }

    private static <N> void visit(N node, Map<N, List<N>> graph, LinkedHashSet<N> visiting, List<List<N>> cycles) {
        if (!visiting.add(node)) {
            var cycle = new ArrayList<N>(visiting);
            cycle.add(node);
            cycles.add(List.copyOf(cycle));
            return;
        }
        for (N next : graph.get(node)) visit(next, graph, visiting, cycles);
        visiting.remove(node);
    }
}
