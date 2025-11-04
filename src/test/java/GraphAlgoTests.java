import graph.core.Graph;
import graph.dagsp.DagShortestPaths;
import graph.scc.Condensation;
import graph.scc.TarjanSCC;
import graph.topo.TopologicalSort;
import metrics.SimpleMetrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GraphAlgoTests {
    @Test
    void sccDetectsCycles() {
        Graph g = new Graph(3);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);
        TarjanSCC s = new TarjanSCC(g, new SimpleMetrics());
        s.run();
        assertEquals(1, s.components().size());
        assertEquals(3, s.components().get(0).size());
    }

    @Test
    void topoOnDAGHasAllNodes() {
        Graph g = new Graph(4);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(0,3,1);
        TarjanSCC s = new TarjanSCC(g, new SimpleMetrics());
        s.run();
        Condensation c = new Condensation(g, s.compId(), s.components().size());
        List<Integer> order = TopologicalSort.kahn(c.dag(), new SimpleMetrics());
        assertEquals(4, order.size());
    }

    @Test
    void dagShortestAndLongest() {
        Graph g = new Graph(5);
        g.addEdge(0,1,2);
        g.addEdge(0,2,1);
        g.addEdge(2,3,1);
        g.addEdge(1,3,1);
        g.addEdge(3,4,3);
        TarjanSCC s = new TarjanSCC(g, new SimpleMetrics());
        s.run();
        Condensation c = new Condensation(g, s.compId(), s.components().size());
        List<Integer> topo = TopologicalSort.kahn(c.dag(), new SimpleMetrics());
        DagShortestPaths.Result sp = DagShortestPaths.shortest(c.dag(), topo, 0, new SimpleMetrics());
        DagShortestPaths.Result lp = DagShortestPaths.longest(c.dag(), topo, 0, new SimpleMetrics());
        assertEquals(5, sp.dist[4]);
        assertEquals(6, lp.dist[4]);
        assertFalse(sp.reconstruct(4).isEmpty());
        assertFalse(lp.reconstruct(4).isEmpty());
    }
}


