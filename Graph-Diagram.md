```mermaid
flowchart LR
    subgraph Users["USER Vertices"]
        U1["U1: Aina"]
        U2["U2: Farid"]
    end

    subgraph Books["BOOK Vertices"]
        B1["B1: Clean Code"]
        B2["B2: Refactoring"]
    end

    subgraph Categories["CATEGORY Vertices"]
        C1["C1: Software Engineering"]
    end

    U1 --- B1
    B1 --- C1
    B2 --- C1
    U2 --- B2
```
