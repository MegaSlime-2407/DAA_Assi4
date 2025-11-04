package graph.topo;

import graph.core.Edge;
import graph.core.Graph;
import metrics.Metrics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class TopologicalSort {
    public static List<Integer> kahn(Graph g, Metrics m) {
        int n = g.n();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) for (Edge e : g.adj().get(u)) indeg[e.v]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) {
            q.add(i);
            m.inc("kahn_push");
        }
        List<Integer> order = new ArrayList<>(n);
        while (!q.isEmpty()) {
            int u = q.remove();
            m.inc("kahn_pop");
            order.add(u);
            for (Edge e : g.adj().get(u)) {
                int v = e.v;
                indeg[v]--;
                if (indeg[v] == 0) {
                    q.add(v);
                    m.inc("kahn_push");
                }
            }
        }
        return order;
    }
}


