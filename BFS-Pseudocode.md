// File: GraphNode.java 

CLASS GraphNode: 

  ENUM NodeType: USER, BOOK, CATEGORY 

  FIELDS: id (STRING), name (STRING), type (NodeType), neighbors (LIST<STRING>) 

  FUNCTION addNeighbor(neighborId): 

    IF neighborId NOT IN neighbors THEN APPEND neighborId TO neighbors 

  END FUNCTION 

END CLASS 

  

// File: UndirectedGraph.java 

CLASS UndirectedGraph: 

  FIELD: nodes (LinkedHashMap<STRING, GraphNode>) 

  

  FUNCTION addNode(id, name, type): 

    Validate non-null/non-blank inputs 

    nodes.putIfAbsent(TRIM(id), NEW GraphNode(TRIM(id), TRIM(name), type)) 

  END FUNCTION 

  

  FUNCTION addUndirectedEdge(id1, id2): 

    IF id1 == NULL OR id2 == NULL OR id1 == id2 THEN RETURN 

    node1 <- nodes.get(id1); node2 <- nodes.get(id2) 

    IF node1 != NULL AND node2 != NULL THEN 

      node1.addNeighbor(id2); node2.addNeighbor(id1) 

    END IF 

  END FUNCTION 

END CLASS 

  

// File: RecommendationService.java 

CLASS RecommendationService: 

  FIELD: graph (UndirectedGraph) 

  

  FUNCTION registerBook(book): 

    IF book == NULL THEN RETURN 

    bookVertexId <- "B" + book.getBookId() 

    categoryVertexId <- "C_" + REPLACE_SPACES(UPPERCASE(TRIM(book.getCategory())), "_") 

    graph.addNode(bookVertexId, book.getTitle(), BOOK) 

    graph.addNode(categoryVertexId, book.getCategory(), CATEGORY) 

    graph.addUndirectedEdge(bookVertexId, categoryVertexId) 

  END FUNCTION 

  

  FUNCTION recordBorrowing(userId, userName, book): 

    IF IsBlank(userId) OR book == NULL THEN RETURN 

    cleanUserId <- TRIM(userId) 

    cleanUserName <- IF IsBlank(userName) THEN cleanUserId ELSE TRIM(userName) 

    bookVertexId <- "B" + book.getBookId() 

    graph.addNode(cleanUserId, cleanUserName, USER) 

    registerBook(book) 

    graph.addUndirectedEdge(cleanUserId, bookVertexId) 

  END FUNCTION 

  

  FUNCTION recommendBooksBFS(startUserId, maxResults) -> LIST<GraphNode>: 

    recommendations <- EMPTY LIST 

    Validate startUserId non-blank, maxResults > 0, and startNode exists with type == USER 

    borrowedBooks <- SET of BOOK neighbor IDs directly connected to startNode 

    visited <- EMPTY SET; queue <- EMPTY FIFO QUEUE; candidateScores <- EMPTY MAP 

    ADD startNode.getId() TO visited; ENQUEUE startNode.getId() INTO queue 

  

    WHILE queue NOT EMPTY DO 

      currId <- DEQUEUE queue; currNode <- graph.getNode(currId) 

      FOR EACH neighborId IN currNode.getNeighbors() DO 

        neighbor <- graph.getNode(neighborId) 

        IF neighbor.getType() == BOOK AND neighborId NOT IN borrowedBooks AND currId != startNode.getId() THEN 

          candidateScores[neighborId] <- candidateScores.getOrDefault(neighborId, 0) + 1 

        END IF 

        IF neighborId NOT IN visited THEN 

          ADD neighborId TO visited; ENQUEUE neighborId INTO queue 

        END IF 

      END FOR 

    END WHILE 

  

    Sort candidateScores keys by score DESC, then ID ASC 

    Append top MIN(maxResults, rankedIds.size()) GraphNodes to recommendations 

    RETURN recommendations 

  END FUNCTION 

END CLASS 

 

FUNCTION RegisterBook(graph, book): 

    IF book == NULL THEN 

        RETURN 

    END IF 

    bookVertexId     <- "B" + book.bookId 

    categoryVertexId <- "C_" + UpperCase(ReplaceSpaces(Trim(book.category), "_")) 

    AddNode(graph, bookVertexId, book.title, BOOK) 

    AddNode(graph, categoryVertexId, book.category, CATEGORY) 

    AddUndirectedEdge(graph, bookVertexId, categoryVertexId) 

END FUNCTION 

  

FUNCTION RecordBorrowing(graph, userId, userName, book): 

    IF IsBlank(userId) OR book == NULL THEN 

        RETURN 

    END IF 

    cleanUserId   <- Trim(userId) 

    cleanUserName <- IF IsBlank(userName) THEN cleanUserId ELSE Trim(userName) 

    bookVertexId  <- "B" + book.bookId 

  

    AddNode(graph, cleanUserId, cleanUserName, USER) 

    RegisterBook(graph, book) 

    AddUndirectedEdge(graph, cleanUserId, bookVertexId) 

END FUNCTION 
