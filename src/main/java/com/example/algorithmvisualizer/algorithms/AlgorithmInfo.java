package com.example.algorithmvisualizer.algorithms;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides information about algorithms for the visualizer.
 */
public class AlgorithmInfo {
    private static final Map<String, AlgorithmDetails> algorithmDetails = new HashMap<>();
    
    static {
        // Initialize algorithm information
        
        // Bubble Sort
        algorithmDetails.put("Bubble Sort", new AlgorithmDetails(
            "Bubble Sort",
            "A simple comparison-based sorting algorithm that repeatedly steps through the list, compares adjacent elements, " +
            "and swaps them if they are in the wrong order. The pass through the list is repeated until the list is sorted.",
            "O(n²)",
            "O(1)",
            "PROCEDURE BubbleSort(A: list of sortable items)\n" +
            "    n ← length(A)\n" +
            "    repeat\n" +
            "        swapped ← false\n" +
            "        for i ← 1 to n-1 inclusive do\n" +
            "            if A[i-1] > A[i] then\n" +
            "                swap(A[i-1], A[i])\n" +
            "                swapped ← true\n" +
            "            end if\n" +
            "        end for\n" +
            "        n ← n - 1\n" +
            "    until not swapped\n" +
            "END PROCEDURE"
        ));
        
        // Selection Sort
        algorithmDetails.put("Selection Sort", new AlgorithmDetails(
            "Selection Sort",
            "An in-place comparison sorting algorithm that divides the input list into two parts: a sorted sublist and an unsorted sublist. " +
            "The algorithm repeatedly selects the smallest element from the unsorted sublist and moves it to the end of the sorted sublist.",
            "O(n²)",
            "O(1)",
            "PROCEDURE SelectionSort(A: list of sortable items)\n" +
            "    n ← length(A)\n" +
            "    for i ← 0 to n-1 do\n" +
            "        min_idx ← i\n" +
            "        for j ← i+1 to n-1 do\n" +
            "            if A[j] < A[min_idx] then\n" +
            "                min_idx ← j\n" +
            "            end if\n" +
            "        end for\n" +
            "        if min_idx ≠ i then\n" +
            "            swap(A[i], A[min_idx])\n" +
            "        end if\n" +
            "    end for\n" +
            "END PROCEDURE"
        ));
        
        // Insertion Sort
        algorithmDetails.put("Insertion Sort", new AlgorithmDetails(
            "Insertion Sort",
            "A simple sorting algorithm that builds the final sorted array one item at a time. " +
            "It is efficient for small data sets and is often used as part of more sophisticated algorithms.",
            "O(n²) worst/average, O(n) best",
            "O(1)",
            "PROCEDURE InsertionSort(A: list of sortable items)\n" +
            "    n ← length(A)\n" +
            "    for i ← 1 to n-1 do\n" +
            "        key ← A[i]\n" +
            "        j ← i-1\n" +
            "        while j ≥ 0 and A[j] > key do\n" +
            "            A[j+1] ← A[j]\n" +
            "            j ← j-1\n" +
            "        end while\n" +
            "        A[j+1] ← key\n" +
            "    end for\n" +
            "END PROCEDURE"
        ));
        
        // Quick Sort
        algorithmDetails.put("Quick Sort", new AlgorithmDetails(
            "Quick Sort",
            "An efficient, divide-and-conquer sorting algorithm that works by selecting a 'pivot' element and partitioning " +
            "the array around the pivot so that elements smaller than the pivot are on the left and elements greater are on the right.",
            "O(n log n) average, O(n²) worst",
            "O(log n)",
            "PROCEDURE QuickSort(A: list of sortable items, low: int, high: int)\n" +
            "    if low < high then\n" +
            "        pivot_index ← Partition(A, low, high)\n" +
            "        QuickSort(A, low, pivot_index - 1)\n" +
            "        QuickSort(A, pivot_index + 1, high)\n" +
            "    end if\n" +
            "END PROCEDURE\n\n" +
            "PROCEDURE Partition(A: list of sortable items, low: int, high: int)\n" +
            "    pivot ← A[high]\n" +
            "    i ← low - 1\n" +
            "    for j ← low to high - 1 do\n" +
            "        if A[j] ≤ pivot then\n" +
            "            i ← i + 1\n" +
            "            swap(A[i], A[j])\n" +
            "        end if\n" +
            "    end for\n" +
            "    swap(A[i + 1], A[high])\n" +
            "    return i + 1\n" +
            "END PROCEDURE"
        ));
        
        // Merge Sort
        algorithmDetails.put("Merge Sort", new AlgorithmDetails(
            "Merge Sort",
            "An efficient, stable, divide-and-conquer sorting algorithm that divides the input array into two halves, " +
            "recursively sorts them, and then merges the sorted halves.",
            "O(n log n)",
            "O(n)",
            "PROCEDURE MergeSort(A: list of sortable items, left: int, right: int)\n" +
            "    if left < right then\n" +
            "        middle ← (left + right) / 2\n" +
            "        MergeSort(A, left, middle)\n" +
            "        MergeSort(A, middle + 1, right)\n" +
            "        Merge(A, left, middle, right)\n" +
            "    end if\n" +
            "END PROCEDURE\n\n" +
            "PROCEDURE Merge(A: list of sortable items, left: int, middle: int, right: int)\n" +
            "    n1 ← middle - left + 1\n" +
            "    n2 ← right - middle\n" +
            "    Create arrays L[n1] and R[n2]\n" +
            "    for i ← 0 to n1-1 do\n" +
            "        L[i] ← A[left + i]\n" +
            "    end for\n" +
            "    for j ← 0 to n2-1 do\n" +
            "        R[j] ← A[middle + 1 + j]\n" +
            "    end for\n" +
            "    i ← 0, j ← 0, k ← left\n" +
            "    while i < n1 and j < n2 do\n" +
            "        if L[i] ≤ R[j] then\n" +
            "            A[k] ← L[i]\n" +
            "            i ← i + 1\n" +
            "        else\n" +
            "            A[k] ← R[j]\n" +
            "            j ← j + 1\n" +
            "        end if\n" +
            "        k ← k + 1\n" +
            "    end while\n" +
            "    Copy remaining elements of L and R\n" +
            "END PROCEDURE"
        ));
        
        // Dijkstra Algorithm
        algorithmDetails.put("Dijkstra Algorithm", new AlgorithmDetails(
            "Dijkstra's Algorithm",
            "A pathfinding algorithm for finding the shortest path between nodes in a graph with non-negative edge weights. " +
            "It builds a shortest-path tree from the starting node to all other nodes in the graph.",
            "O((V + E) log V) with binary heap",
            "O(V)",
            "PROCEDURE Dijkstra(Graph, source)\n" +
            "    dist[source] ← 0\n" +
            "    for each vertex v in Graph do\n" +
            "        if v ≠ source then\n" +
            "            dist[v] ← INFINITY\n" +
            "        end if\n" +
            "        prev[v] ← UNDEFINED\n" +
            "        add v to Q\n" +
            "    end for\n" +
            "    \n" +
            "    while Q is not empty do\n" +
            "        u ← vertex in Q with min dist[u]\n" +
            "        remove u from Q\n" +
            "        \n" +
            "        for each neighbor v of u do\n" +
            "            alt ← dist[u] + length(u, v)\n" +
            "            if alt < dist[v] then\n" +
            "                dist[v] ← alt\n" +
            "                prev[v] ← u\n" +
            "            end if\n" +
            "        end for\n" +
            "    end while\n" +
            "    return dist[], prev[]\n" +
            "END PROCEDURE"
        ));
        
        // BFS
        algorithmDetails.put("Breadth-First Search", new AlgorithmDetails(
            "Breadth-First Search",
            "A graph traversal algorithm that explores all the neighbor nodes at the present depth prior to moving on " +
            "to nodes at the next depth level. It is often used to find the shortest path in unweighted graphs.",
            "O(V + E)",
            "O(V)",
            "PROCEDURE BFS(Graph, start)\n" +
            "    Create a queue Q\n" +
            "    Mark start as visited and enqueue it into Q\n" +
            "    \n" +
            "    while Q is not empty do\n" +
            "        v ← Q.dequeue()\n" +
            "        \n" +
            "        for all unvisited neighbors w of v do\n" +
            "            Mark w as visited\n" +
            "            Enqueue w into Q\n" +
            "        end for\n" +
            "    end while\n" +
            "END PROCEDURE"
        ));
        
        // DFS
        algorithmDetails.put("Depth-First Search", new AlgorithmDetails(
            "Depth-First Search",
            "A graph traversal algorithm that explores as far as possible along each branch before backtracking. " +
            "It uses a stack data structure (or recursion) to remember where it should go when it reaches a dead end.",
            "O(V + E)",
            "O(V)",
            "PROCEDURE DFS(Graph, start)\n" +
            "    Create a stack S\n" +
            "    Push start onto S\n" +
            "    Mark start as visited\n" +
            "    \n" +
            "    while S is not empty do\n" +
            "        v ← S.pop()\n" +
            "        \n" +
            "        for all unvisited neighbors w of v do\n" +
            "            Mark w as visited\n" +
            "            Push w onto S\n" +
            "        end for\n" +
            "    end while\n" +
            "END PROCEDURE"
        ));
        
        // A* Search
        algorithmDetails.put("A* Search", new AlgorithmDetails(
            "A* Search",
            "A pathfinding algorithm that combines Dijkstra's algorithm with a heuristic function to improve performance. " +
            "A* is complete and optimal when using an admissible heuristic, meaning it will always find the shortest path if one exists.",
            "O((V + E) log V) with binary heap",
            "O(V)",
            "PROCEDURE AStar(Graph, start, goal)\n" +
            "    // Create open and closed sets\n" +
            "    openSet ← {start}\n" +
            "    closedSet ← {}\n" +
            "    \n" +
            "    // Initialize costs\n" +
            "    g[start] ← 0  // Cost from start to start\n" +
            "    f[start] ← heuristic(start, goal)  // Estimated total cost\n" +
            "    \n" +
            "    while openSet is not empty do\n" +
            "        current ← vertex in openSet with lowest f value\n" +
            "        \n" +
            "        if current = goal then\n" +
            "            return reconstruct_path(cameFrom, current)\n" +
            "        end if\n" +
            "        \n" +
            "        remove current from openSet\n" +
            "        add current to closedSet\n" +
            "        \n" +
            "        for each neighbor of current do\n" +
            "            if neighbor in closedSet then\n" +
            "                continue\n" +
            "            end if\n" +
            "            \n" +
            "            tentative_g ← g[current] + distance(current, neighbor)\n" +
            "            \n" +
            "            if neighbor not in openSet then\n" +
            "                add neighbor to openSet\n" +
            "            else if tentative_g ≥ g[neighbor] then\n" +
            "                continue  // This is not a better path\n" +
            "            end if\n" +
            "            \n" +
            "            // This path is the best until now\n" +
            "            cameFrom[neighbor] ← current\n" +
            "            g[neighbor] ← tentative_g\n" +
            "            f[neighbor] ← g[neighbor] + heuristic(neighbor, goal)\n" +
            "        end for\n" +
            "    end while\n" +
            "    \n" +
            "    return failure  // No path exists\n" +
            "END PROCEDURE"
        ));
    }
    
    /**
     * Gets information about an algorithm by name.
     */
    public static AlgorithmDetails getAlgorithmDetails(String name) {
        return algorithmDetails.getOrDefault(name, 
            new AlgorithmDetails(name, "No description available.", "-", "-", ""));
    }
    
    /**
     * Class to hold details about an algorithm.
     */
    public static class AlgorithmDetails {
        private final String name;
        private final String description;
        private final String timeComplexity;
        private final String spaceComplexity;
        private final String pseudocode;
        
        public AlgorithmDetails(String name, String description, String timeComplexity, 
                              String spaceComplexity, String pseudocode) {
            this.name = name;
            this.description = description;
            this.timeComplexity = timeComplexity;
            this.spaceComplexity = spaceComplexity;
            this.pseudocode = pseudocode;
        }
        
        public String getName() {
            return name;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getTimeComplexity() {
            return timeComplexity;
        }
        
        public String getSpaceComplexity() {
            return spaceComplexity;
        }
        
        public String getPseudocode() {
            return pseudocode;
        }
    }
} 