import java.util.ArrayList;
import java.util.List;

class Catalog {
    private final List<Book> books = new ArrayList<>(List.of(
            new Book("Фантастика", "Лем", "Солярис", 1961, false),
            new Book("Роман", "Булгаков", "Мастер и Маргарита", 1967, false),
            new Book("Фантастика", "Стругацкие", "Пикник на обочине", 1972, false),
            new Book("Детектив", "Кристи", "Убийство в Восточном экспрессе", 1934, false),
            new Book("Роман", "Толстой", "Анна Каренина", 1878, false),
            new Book("Детектив", "Конан Дойл", "Собака Баскервилей", 1902, false),
            new Book("Фантастика", "Брэдбери", "451 градус по Фаренгейту", 1953, false),
            new Book("Детектив", "Кристи", "Загадка Эндхауза", 1932, false)
    ));

    List<Book> books() {
        return List.copyOf(books);
    }

    int size() {
        return books.size();
    }

    private void requireSelection(int index) {
        if (index < 0 || index >= size()) {
            throw new IllegalArgumentException("Ничего не выбрано");
        }
    }

    Book get(int index) {
        requireSelection(index);
        return books.get(index);
    }

    void add(Book.Input input) {
        books.add(Book.from(input, false));
    }

    void edit(int index, Book.Input input) {
        Book previous = get(index);
        books.set(index, Book.from(input, previous.onLoan()));
    }

    void remove(int index) {
        requireSelection(index);
        books.remove(index);
    }

    void setOnLoan(int index, boolean onLoan) {
        Book book = get(index);
        books.set(index, book.withLoan(onLoan));
    }
}
