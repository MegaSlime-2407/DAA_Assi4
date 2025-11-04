package org.example;

import graph.core.Graph;
import graph.dagsp.DagShortestPaths;
import graph.scc.Condensation;
import graph.scc.TarjanSCC;
import graph.topo.TopologicalSort;
import io.DataLoader;
import metrics.SimpleMetrics;

import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            String[] all = new String[]{
                    "data/small1.json","data/small2.json","data/small3.json",
                    "data/medium1.json","data/medium2.json","data/medium3.json",
                    "data/large1.json","data/large2.json","data/large3.json"
            };
            for (String ds : all) runOnce(ds, 0);
        } else {
            String dataset = args[0];
            int source = args.length > 1 ? Integer.parseInt(args[1]) : 0;
            runOnce(dataset, source);
        }
    }

    private static void runOnce(String dataset, int source) throws Exception {
        Graph g = DataLoader.load(Path.of(dataset));
        SimpleMetrics m = new SimpleMetrics();
        long t0 = System.nanoTime();
        TarjanSCC scc = new TarjanSCC(g, m);
        scc.run();
        List<List<Integer>> comps = scc.components();
        Condensation c = new Condensation(g, scc.compId(), comps.size());
        List<Integer> topo = TopologicalSort.kahn(c.dag(), m);
        int compSource = scc.compId()[Math.min(source, g.n() - 1)];
        DagShortestPaths.Result sp = DagShortestPaths.shortest(c.dag(), topo, compSource, m);
        DagShortestPaths.Result lp = DagShortestPaths.longest(c.dag(), topo, compSource, m);
        long maxLen = Long.MIN_VALUE;
        long lastDist = Long.MAX_VALUE;
        int last = topo.get(topo.size() - 1);
        for (int i = 0; i < lp.dist.length; i++) if (lp.dist[i] > maxLen) maxLen = lp.dist[i];
        if (sp.dist[last] < Long.MAX_VALUE) lastDist = sp.dist[last];
        long totalTime = System.nanoTime() - t0;
        System.out.println("[" + dataset + "] n=" + g.n() + " scc=" + comps.size() + " dagV=" + topo.size() + " critLen=" + maxLen + " shortestToLast=" + (lastDist==Long.MAX_VALUE?"INF":lastDist) + " relax=" + m.get("dag_relax") + " scc_ns=" + m.time("scc_time") + " total_ns=" + totalTime);
    }
}