package catalog;

public class BookGraph {

    private static class Edge {
        final Book target;
        final int weight;

        Edge(Book target, int weight) {
            this.target = target;
            this.weight = weight;
        }
    }

    private static class Node {
        final Book book;
        Edge[] edges = new Edge[8];
        int edgeCount = 0;

        Node(Book book) {
            this.book = book;
        }

        void addEdge(Book target, int weight) {
            for (int i = 0; i < edgeCount; i++) {
                if (sameBook(edges[i].target, target)) {
                    if (weight > edges[i].weight) {
                        edges[i] = new Edge(target, weight);
                    }
                    return;
                }
            }
            if (edgeCount == edges.length) {
                Edge[] bigger = new Edge[edges.length * 2];
                for (int i = 0; i < edgeCount; i++) {
                    bigger[i] = edges[i];
                }
                edges = bigger;
            }
            edges[edgeCount++] = new Edge(target, weight);
        }
    }

    private Node[] nodes = new Node[32];
    private int size = 0;

    public void addBook(Book book) {
        if (book == null || findNodeIndex(book) != -1) {
            return;
        }
        if (size == nodes.length) {
            Node[] bigger = new Node[nodes.length * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = nodes[i];
            }
            nodes = bigger;
        }
        nodes[size++] = new Node(book);
    }

    public void connect(Book a, Book b, int weight) {
        if (a == null || b == null || sameBook(a, b)) {
            return;
        }
        addBook(a);
        addBook(b);

        Node nodeA = nodes[findNodeIndex(a)];
        Node nodeB = nodes[findNodeIndex(b)];

        nodeA.addEdge(b, weight);
        nodeB.addEdge(a, weight);
    }

    public void buildRelationshipEdges(BookArray books) {
        if (books == null) return;

        for (int i = 0; i < books.size(); i++) {
            addBook(books.get(i));
        }

        for (int i = 0; i < books.size(); i++) {
            Book bi = books.get(i);
            for (int j = i + 1; j < books.size(); j++) {
                Book bj = books.get(j);

                boolean sameSubject = bi.getSubject() != null
                        && bj.getSubject() != null
                        && bi.getSubject().equalsIgnoreCase(bj.getSubject());

                boolean sameAuthor = bi.getAuthor() != null
                        && bj.getAuthor() != null
                        && bi.getAuthor().equalsIgnoreCase(bj.getAuthor());

                if (sameAuthor) {
                    connect(bi, bj, 2);
                } else if (sameSubject) {
                    connect(bi, bj, 1);
                }
            }
        }
    }

    public void buildSubjectEdges(BookArray books) {
        buildRelationshipEdges(books);
    }

    public BookArray recommendFrom(BookArray seeds, int maxResults) {
        BookArray recommendations = new BookArray();
        if (seeds == null || seeds.isEmpty() || size == 0 || maxResults <= 0) {
            return recommendations;
        }

        boolean[] visited = new boolean[size];
        int[] queue = new int[size];
        int head = 0;
        int tail = 0;

        for (int i = 0; i < seeds.size(); i++) {
            int idx = findNodeIndex(seeds.get(i));
            if (idx != -1 && !visited[idx]) {
                visited[idx] = true;
                queue[tail++] = idx;
            }
        }

        for (int i = 0; i < tail && recommendations.size() < maxResults; i++) {
            Node current = nodes[queue[i]];
            for (int e = 0; e < current.edgeCount; e++) {
                Edge edge = current.edges[e];
                if (edge.weight >= 2) {
                    int nIdx = findNodeIndex(edge.target);
                    if (nIdx != -1 && !visited[nIdx]) {
                        visited[nIdx] = true;
                        recommendations.add(edge.target);
                        if (recommendations.size() >= maxResults) {
                            break;
                        }
                    }
                }
            }
        }

        while (head < tail && recommendations.size() < maxResults) {
            Node current = nodes[queue[head++]];
            for (int e = 0; e < current.edgeCount; e++) {
                Edge edge = current.edges[e];
                int nIdx = findNodeIndex(edge.target);
                if (nIdx != -1 && !visited[nIdx]) {
                    visited[nIdx] = true;
                    queue[tail++] = nIdx;
                    recommendations.add(edge.target);
                    if (recommendations.size() >= maxResults) {
                        break;
                    }
                }
            }
        }

        return recommendations;
    }

    private int findNodeIndex(Book target) {
        for (int i = 0; i < size; i++) {
            if (sameBook(nodes[i].book, target)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean sameBook(Book a, Book b) {
        if (a == b) return true;
        if (a.getIsbn() != null && b.getIsbn() != null) {
            return a.getIsbn().equalsIgnoreCase(b.getIsbn());
        }
        return a.getTitle().equalsIgnoreCase(b.getTitle());
    }
}