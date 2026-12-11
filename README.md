# Library Management System by GROUP 4

A modular Java console/application **Library Management System (LMS)** developed for **CSF3013 (Data Structure and Algorithms)** at Universiti Malaysia Terengganu (Semester 1, 2026/2027). The system manages book inventory, borrowing queues, sorting and searching operations, and graph-based book recommendations using core data structures and algorithms.

## System Modules & Data Structures
- **Inventory & Book Management:** Uses a **Linked List** and a **Binary Search Tree (BST)** to add, remove, display, and search book records while keeping both structures synchronized.
- **Borrowing & Returning System:** Uses a **FIFO Queue** to enqueue and dequeue borrowing requests, handle unavailable books or empty queues safely, and update book availability upon return.
- **Sorting & Searching:** Implements **two sorting algorithms** (e.g., Merge Sort / Quick Sort / Insertion Sort) on a defined key and **Binary Search** on a sorted collection (distinct from BST search).
- **Book Recommendations:** Models users, books, and categories as a **Graph** and uses **BFS or DFS** traversal to suggest related books based on borrowing history and category links.

## Project Structure & How to Run
- `src/` — Modular Java source files organized by feature/responsibility.
- Compile and run instructions (e.g., using JDK / Apache NetBeans / VS Code) so any group member can test changes locally before opening a pull request.

## How to Compile & Run
1. Open terminal in the `sourcecode` folder:
   ```bash
   cd sourcecode
   javac *.java
   java Main