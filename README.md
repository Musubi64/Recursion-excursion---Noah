# Map Coloring — coding sequence

Work through the six TODOs in order. Run the full test suite after each change. Continue as far as you can.

## Open your copy

Open the [Map Coloring template](https://github.com/Monarch-High-School/csa-map-coloring-template). Select **Use this template > Create a new repository**. Choose **Monarch-High-School** as Owner. Use `map-coloring-YOUR-GITHUB-USERNAME` and **Private**. Keep **Include all branches** off. If your copy already exists, continue in it. Open that copy in Codespaces or local VS Code. Give Archer its repository link.

## What exists at the start

`Node` is complete. It stores names, colors, visit marks, and neighbors. `connect` already adds both directions and prevents duplicates. `MAP` is complete. It reads and checks `.txt` connection lines. The file loop, command-line driver, two-map page and checkpoint tests are supplied.

The starter compiles. Run `./run.sh test` to see which supplied-code and TODO checks pass. TODOs 1–4 build the graph. TODO 5 prints it. TODO 6 colors it.

## The six TODOs

| TODO | Where | What you complete |
|---|---|---|
| 1 | Inside `MapDriver.build` | Read both names. Skip `<->` without storing it. Use index parsing or Scanner. |
| 2 | `MapDriver.find` | Recursively find a named node, using visit marks to stop cycles. |
| 3 | `MapDriver.clearVisited` | Clear search marks throughout the graph. Call with start. |
| 4 | `MapDriver.build` | Find or create the two named nodes, then connect them. |
| 5 | `MapDriver.printColors` | Recursively print each region once as `name: color -> neighbors`, such as `A: 2 -> B C`. Print its actual neighbor names, separated by spaces. Preserve colors and connections. |
| 6 | `Solver.fourColor` | Use recursion to find a valid coloring with colors 1–4. Return whether one exists. Choose your own helpers and traversal. |

Complete the numbered TODOs in `src/MapDriver.java` and `src/Solver.java`. You may add your own solver helpers. Keep the supplied driver. Read [the class reference](API.md).

## Run the full test suite

```bash
./run.sh test
```

TODO 1 reads names inside `build`. The parsing check passes after TODO 4 also constructs the two nodes.

Use this same command after every change. The suite lists passing checks and a total. A check appears after its required TODOs work. The command returns a nonzero status while any check does not pass.

The checks supply small Node graphs to test search and coloring methods. These graphs let you check a method without relying on unfinished file construction. TODO 4 checks your own build against the exact file connections. TODO 6 checks valid colorings, repeated calls and a graph with no four-coloring. Solver tests call only `fourColor` and check results. Review the code for recursion. They do not assign grades.

## After TODO 5: print the graph's colors

```bash
./run.sh build maps/practice.txt
```

Print each reachable region once, for example `A: 0 -> B C`. Include every actual neighbor name. Color 0 means uncolored.
Any traversal order is valid. The supplied driver clears visit marks before and after printing.

## After TODO 6: print a coloring

```bash
./run.sh four maps/practice.txt
```

Compare the printed names with the file. Every region needs a color from 1 through 4.
For every `A <-> B` line, A and B must have different colors.
Normal runs print the graph data without a correctness report. Check the graph and colors visually. Use `./run.sh test` for automated checks.
Try `maps/edge.txt`, `maps/triangle.txt`, and `maps/four-required.txt`. Then use your own map.

## Two-map color check

Open `viewer/graph.html` directly in a browser. It works without a server or Java.
After TODOs 1–5 work:

1. Run `./run.sh build maps/switzerland.txt`.
2. Copy only the printed `name: color -> neighbors` lines.
3. Run `./run.sh view` and keep that terminal open.
4. In Codespaces, open the **Ports** tab. For port **8000**, select **Open in Browser**. The map page opens at that forwarded address.
5. If port 8000 is absent, select **Forward a Port** and enter `8000`. Keep its visibility **Private**.
6. Select **Switzerland**, paste the output, and click **Apply output**.

Use the forwarded URL from **Ports**. Do not type `localhost:8000` into the Chromebook browser.

The graph pane draws the student's printed nodes and connections. It works before the solver; colors are initially 0.
After TODO 6, run `./run.sh four maps/switzerland.txt` in a second terminal. Paste the new output to see the coloring.
For **Practice**, use `maps/practice.txt` and select the matching map. The map has regions A–E, with E in the center.
Other input files use terminal output and tests only.

The page shows the original map, connection file, student-built graph and your printed colors.
Compare the displayed graph with the file. Check missing or extra regions and borders, then check the colors. The page gives no correctness report.
The graph uses only the nodes and neighbors in your pasted output. It stays empty before you paste output. The page does not run Java.
Colors 0–4 mean uncolored, red, blue, yellow and green.
Use terminal output and the full test suite for other input files.

## Your own map

Draw and label a connected paper map. Replace the example in `maps/my-map.txt` with its borders. Write one `A <-> B` connection per line. Do not add comments. Each line after the first must include a region from an earlier line. Use one connected piece per region and no isolated nodes.

```bash
./run.sh four maps/my-map.txt
```

Compare the paper map and file. Then use the printed colors to check every border. Run the full test suite.

## Save your work

```bash
git status
git add src maps
git commit -m "Describe the TODOs you completed"
git push
```

Save your progress even if some TODOs remain. Confirm that the new commit appears on your private GitHub repository. Generated `out/` and `output/` files stay outside commits.

## Environment

Java 17 or later is required for the code. Python 3 is used only to serve the optional map page in Codespaces. The supplied Codespaces configuration requests Java 21 and Python 3.12. Local compilation targets Java 17. Student-account Codespaces execution remains a classroom check.
