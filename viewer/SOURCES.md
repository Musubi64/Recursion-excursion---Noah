# Viewer map source

The canton outlines are adapted from Mikhail Lavrov, *Start Doing Graph Theory*, Figure 1.1, PDF page 16: https://vertex.degree/pdf/book.pdf . Source page: https://vertex.degree/beginning/examples . License: CC BY-SA 4.0, https://creativecommons.org/licenses/by-sa/4.0/ . These adapted outlines are shared under that license.

`switzerland.json` keeps the original geographic paths and their detached pieces. It removes the printed example colors and hatch patterns. Canton numbers and names match the checked December 7 launch assets. Labels use the launch figure's anchors. Small cantons 12 and 16 use leader lines for readable numbers. The JSON includes the source PDF hash. No example solution colors are included.

`maps/switzerland.txt` is the existing 26-canton, 57-border class file, including Bern (2)–Aargau (19). The page colors geographic pieces from pasted `name: color -> neighbors` output. It does not read Java objects or run student methods. Its graph comes only from pasted node and neighbor lines. It does not add nodes or borders from the reference file.

The second map is an original five-region practice drawing. E is the center region; A, B, C and D surround it. Its eight borders match `maps/practice.txt`. `graph.html` embeds both maps. `core.js` reads the pasted output format. Students check graph construction and color conflicts visually. The page uses no external scripts or fonts.
