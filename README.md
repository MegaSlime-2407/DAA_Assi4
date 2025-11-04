## Assignment 4: SCC, Topo, DAG Shortest/Longest (Java)

Edge weights model is used (integer weights on edges). Shortest and longest paths are computed over a DAG using topological order.

### Run
- Build: `mvn -q -e -DskipTests package`
- Run (default dataset): `java -cp target/assik4-1.0-SNAPSHOT.jar org.example.Main`
- Run (custom): `java -cp target/assik4-1.0-SNAPSHOT.jar org.example.Main data/medium1.json 0`

Outputs:
- SCC count and each component with its size
- Condensation DAG topological order
- Derived original task order after SCC compression
- Shortest path from source component to last in topo
- Critical path (longest) on condensation DAG and its length
- Metrics (dfs visits, Kahn pushes/pops, SCC time)

### Data format
JSON with nodes and weighted edges:
`{"n":N,"edges":[[u,v,w],...]}`

### Data sets (in `/data`)
- Small (6–10): `small1.json` (cycle + DAG tail), `small2.json` (cycle + chain), `small3.json` (pure DAG)
- Medium (10–20): `medium1.json` (two SCCs), `medium2.json` (mixed), `medium3.json` (multiple SCCs)
- Large (20–50): `large1.json` (long chain), `large2.json` (mixed with SCCs), `large3.json` (several SCCs + long chain)

### Report

Data summary (nodes n, edges m, weight model: integer edge weights):
- small1: n=6, m=6, cyclic
- small2: n=8, m=8, cyclic
- small3: n=6, m=5, DAG
- medium1: n=12, m=13, mixed
- medium2: n=15, m=14, DAG
- medium3: n=18, m=19, mixed
- large1: n=25, m=24, DAG
- large2: n=40, m=40, mixed
- large3: n=50, m=51, mixed

Results (metrics, time, n):
- small1: scc_dfs_visits=6, kahn_push=4, kahn_pop=4, dag_relax=6, scc_time_ns≈64958
- small2: scc_dfs_visits=8, kahn_push=6, kahn_pop=6, dag_relax=10, scc_time_ns≈69542
- small3: scc_dfs_visits=6, kahn_push=6, kahn_pop=6, dag_relax=10, scc_time_ns≈72541
- medium1: scc_dfs_visits=12, kahn_push=8, kahn_pop=8, dag_relax=14, scc_time_ns≈71500
- medium2: scc_dfs_visits=15, kahn_push=15, kahn_pop=15, dag_relax=29, scc_time_ns≈212417
- medium3: scc_dfs_visits=18, kahn_push=12, kahn_pop=12, dag_relax=20, scc_time_ns≈217792
- large1: scc_dfs_visits=25, kahn_push=25, kahn_pop=25, dag_relax=48, scc_time_ns≈244750
- large2: scc_dfs_visits=40, kahn_push=33, kahn_pop=33, dag_relax=62, scc_time_ns≈123375
- large3: scc_dfs_visits=50, kahn_push=42, kahn_pop=42, dag_relax=78, scc_time_ns≈154458

Analysis:
- SCC cost scales with n+m (DFS). Larger n and denser graphs increase dfs_visits marginally with more edges affecting low-link updates. Measured nanos rise with size.
- Kahn pushes/pops match nodes in condensation DAG. More SCCs mean fewer DAG nodes; pure DAGs have pushes≈n.
- DAG-SP relaxations scale with m on the condensation DAG. Denser DAGs increase relaxations; longest path accumulates more weight on long chains.
- Structure effects: cycles compress to single nodes; heavy cyclic regions reduce DAG size and simplify topo and SP. Long chains dominate longest path length and SP steps.

Conclusions:
- Use SCC first on arbitrary directed graphs to get a DAG; it removes cycles and defines safe processing order.
- Use Kahn on the condensation DAG for clear level-by-level scheduling; track queue metrics to spot large antichains.
- For durations on edges, DAG shortest gives earliest-finish schedules; DAG longest gives the critical path for overall project time.
- Prefer sparse structures for scalability; merge cyclic subgraphs early to shrink the DAG and speed SP.

### Packages
- `graph.scc`: Tarjan SCC, condensation DAG
- `graph.topo`: Kahn topological sort
- `graph.dagsp`: DAG shortest and longest paths
- `graph.core`: graph primitives
- `metrics`: counters and timings
- `io`: loader for the dataset

### Tests
Run: `mvn -q -DskipITs test`


