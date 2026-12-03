package atf.governance.graph;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DirectedGraphsTest {
    @Test void cycleRepairRetainsDeterministicPathsAndImmutableFacts() {
        var cyclic = new LinkedHashMap<String, List<String>>();
        cyclic.put("adapter", List.of("core")); cyclic.put("core", List.of("adapter"));
        var paths = DirectedGraphs.cycles(cyclic);
        assertEquals(List.of("adapter", "core", "adapter"), paths.get(0));
        assertThrows(UnsupportedOperationException.class, () -> paths.get(0).add("other"));
        assertTrue(DirectedGraphs.cycles(Map.of("adapter", List.of("core"), "core", List.of())).isEmpty());
    }

    @Test void graphAdmissionRejectsEmptyAndUnknownEdgesThenAllowsACompleteGraph() {
        assertThrows(IllegalArgumentException.class, () -> DirectedGraphs.cycles(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> DirectedGraphs.cycles(Map.of("adapter", List.of("missing"))));
        var graph = Map.of("adapter", List.of("core"), "core", List.of("adapter"));
        assertEquals(Set.of("adapter", "core"), DirectedGraphs.reachable(graph, List.of("adapter")));
        assertThrows(IllegalArgumentException.class, () -> DirectedGraphs.reachable(graph, List.of()));
        assertThrows(UnsupportedOperationException.class, () -> DirectedGraphs.reachable(graph, List.of("core")).clear());
    }
}
