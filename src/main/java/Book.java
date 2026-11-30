record Book(String genre, String author, String title, int year, boolean onLoan) {
    record Input(String genre, String author, String title, String year) {}

    static Book from(Input input, boolean onLoan) {
        if (input.genre().isBlank() || input.author().isBlank() || input.title().isBlank() || input.year().isBlank()) {
            throw new IllegalArgumentException("Поля не заполнены");
        }
        try {
            int year = Integer.parseInt(input.year().strip());
            return new Book(input.genre().strip(), input.author().strip(), input.title().strip(), year, onLoan);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Год должен быть числом", e);
        }
    }

    Book withLoan(boolean onLoan) {
        return new Book(genre, author, title, year, onLoan);
    }

    @Override
    public String toString() {
        return (onLoan ? "[выдана] " : "") + author + " — " + title;
    }
}
