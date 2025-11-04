package graph.dagsp;

import graph.core.Edge;
import graph.core.Graph;
import metrics.Metrics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DagShortestPaths {
    public static class Result {
        public final long[] dist;
        public final int[] parent;
        public Result(long[] dist, int[] parent) { this.dist = dist; this.parent = parent; }
        public List<Integer> reconstruct(int t) {
            List<Integer> path = new ArrayList<>();
            if (dist[t] == Long.MAX_VALUE) return path;
            int cur = t;
            while (cur != -1) {
                path.add(0, cur);
                cur = parent[cur];
            }
            return path;
        }
    }

    public static Result shortest(Graph g, List<Integer> topo, int s, Metrics m) {
        long[] d = new long[g.n()];
        int[] p = new int[g.n()];
        Arrays.fill(d, Long.MAX_VALUE);
        Arrays.fill(p, -1);
        d[s] = 0;
        for (int u : topo) if (d[u] != Long.MAX_VALUE) for (Edge e : g.adj().get(u)) {
            long nd = d[u] + e.w;
            if (nd < d[e.v]) {
                d[e.v] = nd;
                p[e.v] = u;
                if (m != null) m.inc("dag_relax");
            }
        }
        return new Result(d, p);
    }

    public static Result longest(Graph g, List<Integer> topo, int s, Metrics m) {
        long[] d = new long[g.n()];
        int[] p = new int[g.n()];
        Arrays.fill(d, Long.MIN_VALUE);
        Arrays.fill(p, -1);
        d[s] = 0;
        for (int u : topo) if (d[u] != Long.MIN_VALUE) for (Edge e : g.adj().get(u)) {
            long nd = d[u] + e.w;
            if (nd > d[e.v]) {
                d[e.v] = nd;
                p[e.v] = u;
                if (m != null) m.inc("dag_relax");
            }
        }
        return new Result(d, p);
    }
}


