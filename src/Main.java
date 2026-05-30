import java.util.*;
import java.io.*;

public class Main {

    public static void main(String[] args) throws IOException {
        InputStream inputStream;
        File f = new File("dados/entrada_dados.txt");
        if (f.exists()) {
            inputStream = new FileInputStream(f);
        } else {
            inputStream = System.in;
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
        StreamTokenizer in = new StreamTokenizer(br);
        StringBuilder sb = new StringBuilder();

        while (in.nextToken() != StreamTokenizer.TT_EOF) {
            int N = (int) in.nval;
            in.nextToken(); int M = (int) in.nval;
            in.nextToken(); int C = (int) in.nval;
            in.nextToken(); int K = (int) in.nval;

            if (N == 0 && M == 0 && C == 0 && K == 0) break;

            @SuppressWarnings("unchecked")
            List<int[]>[] adj = new List[N];
            for (int i = 0; i < N; i++) adj[i] = new ArrayList<>();

            int[] routeEdgeWeight = new int[C];
            Arrays.fill(routeEdgeWeight, Integer.MAX_VALUE);

            for (int i = 0; i < M; i++) {
                in.nextToken(); int u = (int) in.nval;
                in.nextToken(); int v = (int) in.nval;
                in.nextToken(); int p = (int) in.nval;
                adj[u].add(new int[]{v, p});
                adj[v].add(new int[]{u, p});

                int lo = Math.min(u, v);
                int hi = Math.max(u, v);
                if (hi == lo + 1 && lo < C - 1) {
                    routeEdgeWeight[lo] = Math.min(routeEdgeWeight[lo], p);
                }
            }

            long[] routeCost = new long[C];
            routeCost[C - 1] = 0;
            for (int i = C - 2; i >= 0; i--) {
                long w = (routeEdgeWeight[i] == Integer.MAX_VALUE) ? 0L : routeEdgeWeight[i];
                routeCost[i] = w + routeCost[i + 1];
            }

            boolean[] isRouteCity = new boolean[N];
            for (int i = 0; i < C; i++) isRouteCity[i] = true;

            long[] dist = new long[N];
            Arrays.fill(dist, Long.MAX_VALUE);
            dist[K] = 0;

            PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
            pq.offer(new long[]{0L, K});

            while (!pq.isEmpty()) {
                long[] cur = pq.poll();
                long d = cur[0];
                int u = (int) cur[1];

                if (d > dist[u]) continue;
                if (isRouteCity[u]) continue;

                for (int[] edge : adj[u]) {
                    int v = edge[0];
                    int w = edge[1];
                    if (dist[u] + w < dist[v]) {
                        dist[v] = dist[u] + w;
                        pq.offer(new long[]{dist[v], v});
                    }
                }
            }

            long ans = Long.MAX_VALUE;
            for (int i = 0; i < C; i++) {
                if (dist[i] < Long.MAX_VALUE) {
                    long candidate = dist[i] + routeCost[i];
                    if (candidate < ans) ans = candidate;
                }
            }

            sb.append(ans).append('\n');
        }

        System.out.print(sb);
    }
}