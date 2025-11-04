package io;

import graph.core.Graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {
    public static Graph load(Path path) throws IOException {
        String s = Files.readString(path);
        s = s.replaceAll("\n", "").replaceAll("\r", "");
        int n = parseIntField(s, "\"n\"");
        Graph g = new Graph(n);
        List<int[]> edges = parseEdges(s);
        for (int[] e : edges) g.addEdge(e[0], e[1], e[2]);
        return g;
    }

    private static int parseIntField(String s, String key) {
        int i = s.indexOf(key);
        if (i < 0) return 0;
        i = s.indexOf(':', i) + 1;
        int j = i;
        while (j < s.length() && Character.isWhitespace(s.charAt(j))) j++;
        int k = j;
        while (k < s.length() && Character.isDigit(s.charAt(k))) k++;
        return Integer.parseInt(s.substring(j, k));
    }

    private static List<int[]> parseEdges(String s) {
        List<int[]> out = new ArrayList<>();
        int i = s.indexOf("\"edges\"");
        if (i < 0) return out;
        i = s.indexOf('[', i);
        int depth = 0;
        int start = -1;
        for (int p = i; p < s.length(); p++) {
            char c = s.charAt(p);
            if (c == '[') {
                if (depth == 1) start = p + 1;
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth == 1) {
                    String tuple = s.substring(start, p).trim();
                    if (!tuple.isEmpty()) {
                        String[] parts = tuple.split(",");
                        int u = Integer.parseInt(parts[0].trim());
                        int v = Integer.parseInt(parts[1].trim());
                        int w = parts.length > 2 ? Integer.parseInt(parts[2].trim()) : 1;
                        out.add(new int[]{u, v, w});
                    }
                }
                if (depth == 0) break;
            }
        }
        return out;
    }
}


