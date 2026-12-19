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

    // Loads sample books into the catalog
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
