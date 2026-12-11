```text
ALGORITHM RecommendBooksBFS(graph, startUserId, maxResults)
INPUT:
  graph        -> undirected graph storing vertices (USER, BOOK, CATEGORY) and adjacency lists
  startUserId  -> ID of the target USER vertex
  maxResults   -> maximum number of book recommendations to return
OUTPUT:
  recommendations -> list of unread BOOK vertices discovered via BFS

BEGIN
  IF startUserId is NULL or NOT graph.hasNode(startUserId) THEN
    THROW error("Unknown user ID")
  END IF

  IF graph.getNode(startUserId).type != USER THEN
    THROW error("Starting node must be a USER")
  END IF

  IF maxResults <= 0 THEN
    RETURN empty list
  END IF

  // Record books already connected to (borrowed by) the target user
  borrowedBooks <- empty SET
  FOR EACH neighborId IN graph.getNeighbors(startUserId) DO
    neighbor <- graph.getNode(neighborId)
    IF neighbor.type == BOOK THEN
      ADD neighborId TO borrowedBooks
    END IF
  END FOR

  visited <- empty SET
  queue   <- empty QUEUE (FIFO)
  scores  <- empty MAP (bookId -> integer frequency count)

  ADD startUserId TO visited
  ENQUEUE startUserId INTO queue

  WHILE queue IS NOT EMPTY DO
    currentId <- DEQUEUE FROM queue

    FOR EACH nextId IN graph.getNeighbors(currentId) DO
      IF nextId IS NOT IN visited THEN
        ADD nextId TO visited
        ENQUEUE nextId INTO queue

        nextNode <- graph.getNode(nextId)
        IF nextNode.type == BOOK AND nextId IS NOT IN borrowedBooks THEN
          scores[nextId] <- scores.getOrDefault(nextId, 0) + 1
        END IF
      END IF
    END FOR
  END WHILE

  // Rank candidate books by connection count (descending), then return top maxResults
  rankedBooks <- SORT keys of scores BY scores[bookId] DESC, bookId ASC
  recommendations <- empty LIST

  FOR i FROM 0 TO MIN(maxResults, LENGTH(rankedBooks)) - 1 DO
    ADD graph.getNode(rankedBooks[i]) TO recommendations
  END FOR

  RETURN recommendations
END
```
