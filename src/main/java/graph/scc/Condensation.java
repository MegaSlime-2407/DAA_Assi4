package graph.scc;

import graph.core.Edge;
import graph.core.Graph;

import java.util.HashSet;
import java.util.Set;

public class Condensation {
    private final Graph g;
    private final int[] compId;
    private Graph dag;

    public Condensation(Graph g, int[] compId, int numComps) {
        this.g = g;
        this.compId = compId;
        this.dag = new Graph(numComps);
        build();
    }

    private void build() {
        Set<Long> seen = new HashSet<>();
        for (int u = 0; u < g.n(); u++) {
            int cu = compId[u];
            for (Edge e : g.adj().get(u)) {
                int cv = compId[e.v];
                if (cu != cv) {
                    long key = (((long) cu) << 32) | (cv & 0xffffffffL);
                    if (seen.add(key)) dag.addEdge(cu, cv, e.w);
                }
            }
        }
    }

    public Graph dag() {
        return dag;
    }
}


