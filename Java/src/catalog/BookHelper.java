package catalog;

public class BookHelper {

    private static final BookTree catalog = new BookTree();
    private static boolean initialized;

    public BookHelper() {
        if (!initialized) {
            SampleBooks();
            initialized = true;
        }
    }

    // Loads sample books into the catalog (3 per subject)
    private void SampleBooks() {

        // Mathematics
        add("Introduction to Algebra", "John Smith",
                "Mathematics", 2020, "ISBN-001");
        add("Advanced Geometry", "Michael Brown",
                "Mathematics", 2021, "ISBN-002");
        add("Basic Calculus", "Robert Wilson",
                "Mathematics", 2022, "ISBN-003");

        // Science
        add("Basic Biology", "Jane Doe",
                "Science", 2021, "ISBN-004");
        add("Introduction to Chemistry", "Sarah Lee",
                "Science", 2022, "ISBN-005");
        add("Fundamentals of Physics", "David Clark",
                "Science", 2023, "ISBN-006");

        // English
        add("Academic Writing Essentials", "Emily Taylor",
                "English", 2020, "ISBN-007");
        add("Grammar and Composition", "Daniel Harris",
                "English", 2021, "ISBN-008");
        add("Readings in World Literature", "Olivia Martinez",
                "English", 2022, "ISBN-009");

        // Filipino
        add("Komunikasyon sa Akademikong Filipino", "Pedro Tolentino",
                "Filipino", 2020, "ISBN-010");
        add("Retorika at Malikhaing Pagsulat", "Nora Dimaculangan",
                "Filipino", 2021, "ISBN-011");
        add("Panitikan ng Pilipinas", "Gabriel Mercado",
                "Filipino", 2022, "ISBN-012");

        // Social Studies
        add("Philippine History Overview", "Victor Ocampo",
                "Social Studies", 2020, "ISBN-013");
        add("Principles of Economics", "Karen Lim",
                "Social Studies", 2021, "ISBN-014");
        add("Social Psychology", "Thomas Castillo",
                "Social Studies", 2023, "ISBN-015");

        // Arts and Humanities
        add("Understanding Visual Arts", "Faith Soriano",
                "Arts and Humanities", 2020, "ISBN-016");
        add("Introduction to Philosophy", "Thomas Castillo",
                "Arts and Humanities", 2021, "ISBN-017");
        add("Foundations of Theater Arts", "Rachel Del Rosario",
                "Arts and Humanities", 2022, "ISBN-018");

        // Technical & Vocational Education
        add("Electrical Safety and Wiring Basics", "Ben Gonzales",
                "Technical & Vocational Education", 2021, "ISBN-019");
        add("Technical Drafting and Blueprints", "Isabel Hernandez",
                "Technical & Vocational Education", 2022, "ISBN-020");
        add("Workshop Tools and Maintenance", "Dennis Morales",
                "Technical & Vocational Education", 2023, "ISBN-021");

        // Technology and Computer Studies
        add("Programming Logic with Java", "Marco Garcia",
                "Technology and Computer Studies", 2022, "ISBN-022");
        add("Database Design Fundamentals", "Angela Torres",
                "Technology and Computer Studies", 2023, "ISBN-023");
        add("Computer Networks Essentials", "Joshua Flores",
                "Technology and Computer Studies", 2024, "ISBN-024");
    }

    // Internal method for inserting sample books
    private void add(String title, String author,
                     String subject, int year, String isbn) {

        catalog.insert(
            new Book(title, author, subject, year, isbn)
        );
    }

    // ADMIN: Adds a new book
    public void addBook(String title, String author,
                        String subject, int year, String isbn) {

        if (title == null || title.trim().isEmpty()
                || author == null || author.trim().isEmpty()
                || subject == null || subject.trim().isEmpty()
                || isbn == null || isbn.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Please complete all book fields."
            );
        }

        if (containsIsbn(isbn)) {
            throw new IllegalArgumentException(
                "A book with this ISBN already exists."
            );
        }

        add(title.trim(), author.trim(),
                subject.trim(), year, isbn.trim());
    }

    // Checks whether an ISBN already exists
    private boolean containsIsbn(String isbn) {

        BookArray books = catalog.getAllBooksSorted();

        for (int i = 0; i < books.size(); i++) {

            if (books.get(i).getIsbn()
                    .equalsIgnoreCase(isbn.trim())) {
                return true;
            }
        }

        return false;
    }

    // ADMIN: Removes a book using its ISBN
    public boolean removeBookByIsbn(String isbn) {

        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }

        return catalog.removeByIsbn(isbn.trim());
    }

    // Gets books according to their subject
    public BookArray getBooksBySubject(String subject) {

        BookArray results = new BookArray();

        if (subject == null) {
            return results;
        }

        BookArray allBooks = catalog.getAllBooksSorted();

        for (int i = 0; i < allBooks.size(); i++) {

            Book book = allBooks.get(i);

            if (book.getSubject().equalsIgnoreCase(subject.trim())) {
                results.add(book);
            }
        }

        return results;
    }

    // Searches books by title, author, or subject
    public BookArray searchBooks(String query) {
        return catalog.searchBooks(query);
    }

    // Searches books by publication year
    public BookArray getBooksByYear(int year) {
        return catalog.searchByYear(year);
    }

    // Filters books within a year range
    public BookArray getBooksByYearRange(int minYear, int maxYear) {
        return catalog.filterByYearRange(minYear, maxYear);
    }

    // Retrieves all books in sorted order
    public BookArray getAllBooksSorted() {
        return catalog.getAllBooksSorted();
    }

    // Returns the total number of books
    public int getCatalogSize() {
        return catalog.size();
    }
}