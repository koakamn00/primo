import java.io.*;
import java.util.*;

class EdgeIn {
    String from;
    String to;
    int w;
    EdgeIn(String f, String t, int ww) { from=f; to=t; w=ww; }
}

class GraphData {
    int id;
    ArrayList<String> nodes = new ArrayList<String>();
    ArrayList<EdgeIn> edges = new ArrayList<EdgeIn>();
}

class AlgoEdge {
    int u;
    int v;
    int w;
    AlgoEdge(int uu, int vv, int ww) { u=uu; v=vv; w=ww; }
}

class AlgoResult {
    ArrayList<AlgoEdge> mstEdges = new ArrayList<AlgoEdge>();
    long totalCost;
    int operations;
    double execMs;
}

public class PrimOnly {

    private static void skipWS(String text, int[] idx) {
        while (idx[0] < text.length()) {
            char c = text.charAt(idx[0]);
            if (c==' ' || c=='\n' || c=='\r' || c=='\t' || c==',') idx[0]++;
            else break;
        }
    }

    private static void expectChar(String text, int[] idx, char expected) {
        skipWS(text, idx);
        if (idx[0] < text.length() && text.charAt(idx[0]) == expected) {
            idx[0]++;
        } else {
            while (idx[0] < text.length() && text.charAt(idx[0]) != expected) {
                idx[0]++;
            }
            if (idx[0] < text.length()) idx[0]++;
        }
    }

    private static String readToken(String text, int[] idx) {
        skipWS(text, idx);
        if (idx[0] >= text.length()) return "";
        char c = text.charAt(idx[0]);

        if (c == '\"') {
            int start = idx[0];
            idx[0]++;
            while (idx[0] < text.length() && text.charAt(idx[0]) != '\"') idx[0]++;
            int end = idx[0];
            if (idx[0] < text.length()) idx[0]++;
            return text.substring(start, end+1);
        } else {
            int start = idx[0];
            while (idx[0] < text.length()) {
                char cc = text.charAt(idx[0]);
                if (Character.isLetterOrDigit(cc) || cc=='_' || cc=='-' || cc=='.') idx[0]++;
                else break;
            }
            return text.substring(start, idx[0]);
        }
    }

    private static String stripQuotes(String s) {
        if (s.length() >= 2 && s.charAt(0)=='\"' && s.charAt(s.length()-1)=='\"')
            return s.substring(1, s.length()-1);
        return s;
    }

    private static ArrayList<String> parseNodesArray(String text, int[] idx) {
        ArrayList<String> res = new ArrayList<String>();
        skipWS(text, idx);
        expectChar(text, idx, '[');
        skipWS(text, idx);
        while (idx[0] < text.length() && text.charAt(idx[0]) != ']') {
            String tok = readToken(text, idx);
            res.add(stripQuotes(tok));
            skipWS(text, idx);
            if (idx[0] < text.length() && text.charAt(idx[0]) == ',') idx[0]++;
            skipWS(text, idx);
        }
        expectChar(text, idx, ']');
        return res;
    }

    private static ArrayList<EdgeIn> parseEdgesArray(String text, int[] idx) {
        ArrayList<EdgeIn> res = new ArrayList<EdgeIn>();
        expectChar(text, idx, '[');
        skipWS(text, idx);
        while (idx[0] < text.length() && text.charAt(idx[0]) != ']') {
            expectChar(text, idx, '{');
            String from=""; String to=""; int w=0;
            while (idx[0] < text.length() && text.charAt(idx[0]) != '}') {
                skipWS(text, idx);
                String key = readToken(text, idx);
                key = stripQuotes(key);
                skipWS(text, idx);
                expectChar(text, idx, ':');
                skipWS(text, idx);
                if ("from".equals(key)) {
                    String v = readToken(text, idx);
                    from = stripQuotes(v);
                } else if ("to".equals(key)) {
                    String v = readToken(text, idx);
                    to = stripQuotes(v);
                } else if ("weight".equals(key)) {
                    String v = readToken(text, idx);
                    try { w = Integer.parseInt(v); } catch (Exception e){ w=0; }
                } else {
                    String dummy = readToken(text, idx);
                }
                skipWS(text, idx);
                if (idx[0] < text.length() && text.charAt(idx[0]) == ',') idx[0]++;
            }
            expectChar(text, idx, '}');
            res.add(new EdgeIn(from,to,w));
            skipWS(text, idx);
            if (idx[0] < text.length() && text.charAt(idx[0]) == ',') idx[0]++;
            skipWS(text, idx);
        }
        expectChar(text, idx, ']');
        return res;
    }

    private static ArrayList<GraphData> parseInput(String text) {
        ArrayList<GraphData> graphs = new ArrayList<GraphData>();
        int[] idx = new int[]{0};
        skipWS(text, idx);
        expectChar(text, idx, '{');
        skipWS(text, idx);

        while (idx[0] < text.length() && text.charAt(idx[0]) != '}') {
            String key = readToken(text, idx);
            key = stripQuotes(key);
            skipWS(text, idx);
            expectChar(text, idx, ':');
            skipWS(text, idx);

            if ("graphs".equals(key)) {
                expectChar(text, idx, '[');
                skipWS(text, idx);
                while (idx[0] < text.length() && text.charAt(idx[0]) != ']') {
                    expectChar(text, idx, '{');
                    GraphData g = new GraphData();
                    g.id = -1;
                    while (idx[0] < text.length() && text.charAt(idx[0]) != '}') {
                        String gkey = readToken(text, idx);
                        gkey = stripQuotes(gkey);
                        skipWS(text, idx);
                        expectChar(text, idx, ':');
                        skipWS(text, idx);
                        if ("id".equals(gkey)) {
                            String tok = readToken(text, idx);
                            try { g.id = Integer.parseInt(tok); } catch (Exception e){ g.id=-1; }
                        } else if ("nodes".equals(gkey)) {
                            g.nodes = parseNodesArray(text, idx);
                        } else if ("edges".equals(gkey)) {
                            g.edges = parseEdgesArray(text, idx);
                        } else {
                            String dummy = readToken(text, idx);
                        }
                        skipWS(text, idx);
                        if (idx[0] < text.length() && text.charAt(idx[0]) == ',') idx[0]++;
                        skipWS(text, idx);
                    }
                    expectChar(text, idx, '}');
                    graphs.add(g);
                    skipWS(text, idx);
                    if (idx[0] < text.length() && text.charAt(idx[0]) == ',') idx[0]++;
                    skipWS(text, idx);
                }
                expectChar(text, idx, ']');
            } else {
                String dummy = readToken(text, idx);
            }
            skipWS(text, idx);
            if (idx[0] < text.length() && text.charAt(idx[0]) == ',') idx[0]++;
            skipWS(text, idx);
        }
        expectChar(text, idx, '}');
        return graphs;
    }


    private static AlgoResult runPrim(GraphData g) {
        AlgoResult res = new AlgoResult();
        res.totalCost = 0L;
        res.operations = 0;


        HashMap<String,Integer> idMap = new HashMap<String,Integer>();
        for (int i = 0; i < g.nodes.size(); i++) {
            idMap.put(g.nodes.get(i), i);
        }


        ArrayList<ArrayList<AlgoEdge> > adj =
                new ArrayList<ArrayList<AlgoEdge> >(g.nodes.size());
        for (int i = 0; i < g.nodes.size(); i++) adj.add(new ArrayList<AlgoEdge>());

        for (int i = 0; i < g.edges.size(); i++) {
            EdgeIn e = g.edges.get(i);
            int u = idMap.get(e.from).intValue();
            int v = idMap.get(e.to).intValue();
            int w = e.w;
            adj.get(u).add(new AlgoEdge(u,v,w));
            adj.get(v).add(new AlgoEdge(v,u,w));
        }

        boolean[] inMST = new boolean[g.nodes.size()];
        for (int i=0;i<inMST.length;i++) inMST[i]=false;

        PriorityQueue<AlgoEdge> pq = new PriorityQueue<AlgoEdge>(
                100,
                new Comparator<AlgoEdge>() {
                    public int compare(AlgoEdge a, AlgoEdge b) {
                        return a.w - b.w;
                    }
                }
        );

        long t0 = System.nanoTime();

        int start = 0;
        inMST[start] = true;

        for (int k = 0; k < adj.get(start).size(); k++) {
            pq.add(adj.get(start).get(k));
            res.operations++;
        }

        int edgesAdded = 0;
        while (!pq.isEmpty() && edgesAdded < g.nodes.size()-1) {
            AlgoEdge cur = pq.poll();
            res.operations++;

            int v = cur.v;
            res.operations++;
            if (inMST[v]) continue;

            inMST[v] = true;
            res.totalCost += cur.w;
            res.mstEdges.add(cur);
            edgesAdded++;

            ArrayList<AlgoEdge> lst = adj.get(v);
            for (int kk = 0; kk < lst.size(); kk++) {
                AlgoEdge ne = lst.get(kk);
                int nxt = ne.v;
                res.operations++;
                if (!inMST[nxt]) {
                    pq.add(ne);
                    res.operations++;
                }
            }
        }

        long t1 = System.nanoTime();
        res.execMs = (t1 - t0) / 1_000_000.0;
        return res;
    }


    private static void printOutput(ArrayList<GraphData> graphs) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"results\": [\n");

        for (int gi = 0; gi < graphs.size(); gi++) {
            GraphData g = graphs.get(gi);

            AlgoResult primRes = runPrim(g);

            sb.append("    {\n");
            sb.append("      \"graph_id\": ").append(g.id).append(",\n");
            sb.append("      \"input_stats\": {\n");
            sb.append("        \"vertices\": ").append(g.nodes.size()).append(",\n");
            sb.append("        \"edges\": ").append(g.edges.size()).append("\n");
            sb.append("      },\n");

            sb.append("      \"prim\": {\n");
            sb.append("        \"mst_edges\": [\n");
            for (int ei = 0; ei < primRes.mstEdges.size(); ei++) {
                AlgoEdge e = primRes.mstEdges.get(ei);
                String fromName = g.nodes.get(e.u);
                String toName   = g.nodes.get(e.v);
                sb.append("          {\"from\": \"").append(fromName)
                        .append("\", \"to\": \"").append(toName)
                        .append("\", \"weight\": ").append(e.w).append("}");
                if (ei + 1 < primRes.mstEdges.size()) sb.append(",");
                sb.append("\n");
            }
            sb.append("        ],\n");
            sb.append("        \"total_cost\": ").append(primRes.totalCost).append(",\n");
            sb.append("        \"operations_count\": ").append(primRes.operations).append(",\n");
            sb.append("        \"execution_time_ms\": ")
                    .append(String.format(Locale.US, "%.2f", primRes.execMs)).append("\n");
            sb.append("      }\n");

            sb.append("    }");
            if (gi + 1 < graphs.size()) sb.append(",");
            sb.append("\n");
        }

        sb.append("  ]\n");
        sb.append("}\n");

        System.out.print(sb.toString());
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder all = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            all.append(line).append("\n");
        }
        ArrayList<GraphData> graphs = parseInput(all.toString());
        printOutput(graphs);
    }
}
