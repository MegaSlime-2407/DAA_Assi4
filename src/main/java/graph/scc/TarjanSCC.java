package graph.scc;

import graph.core.Edge;
import graph.core.Graph;
import metrics.Metrics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class TarjanSCC {
    private final Graph g;
    private final Metrics m;
    private int time = 0;
    private final int[] disc;
    private final int[] low;
    private final boolean[] inStack;
    private final Deque<Integer> stack = new ArrayDeque<>();
    private final List<List<Integer>> components = new ArrayList<>();
    private final int[] compId;

    public TarjanSCC(Graph g, Metrics m) {
        this.g = g;
        this.m = m;
        int n = g.n();
        disc = new int[n];
        low = new int[n];
        inStack = new boolean[n];
        compId = new int[n];
        for (int i = 0; i < n; i++) {
            disc[i] = -1;
            compId[i] = -1;
        }
    }

    public void run() {
        long t0 = System.nanoTime();
        for (int i = 0; i < g.n(); i++) if (disc[i] == -1) dfs(i);
        m.setTime("scc_time", System.nanoTime() - t0);
    }

    private void dfs(int u) {
        m.inc("scc_dfs_visits");
        disc[u] = low[u] = ++time;
        stack.push(u);
        inStack[u] = true;
        for (Edge e : g.adj().get(u)) {
            int v = e.v;
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                inStack[v] = false;
                comp.add(v);
                compId[v] = components.size();
                if (v == u) break;
            }
            components.add(comp);
        }
    }

    public List<List<Integer>> components() {
        return components;
    }

    public int[] compId() {
        return compId;
    }
}


