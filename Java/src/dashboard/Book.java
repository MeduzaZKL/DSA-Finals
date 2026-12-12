package dashboard;

public class Book {
    private final String title;
    private final String author;
    private final String subject;
    private final int year;
    private final String isbn;

    public Book(String title, String author, String subject, int year, String isbn) {
        this.title = title;
        this.author = author;
        this.subject = subject;
        this.year = year;
        this.isbn = isbn;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getSubject() { return subject; }
    public int getYear() { return year; }
    public String getIsbn() { return isbn; }

    @Override
    public String toString() {
        return title + " — " + author + " (" + year + ")";
    }
}
