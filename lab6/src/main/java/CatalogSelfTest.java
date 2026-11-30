class CatalogSelfTest {
    static void run() {
        Catalog catalog = new Catalog();
        System.out.printf("1) Записей в начале: %d%n", catalog.size());

        String added = outcome(() -> catalog.add(new Book.Input("Фантастика", "Лем", "Эдем", "1959")));
        System.out.printf("2) Добавили: %s; записей: %d%n", added, catalog.size());

        String edited = outcome(() -> catalog.edit(3, new Book.Input("Детектив", "Кристи", "Десять негритят", "1939")));
        System.out.printf("3) Изменили запись 3: %s; строка: %s%n", edited, catalog.get(3));

        String removed = outcome(() -> catalog.remove(0));
        System.out.printf("4) Удалили запись 0: %s; записей: %d; первая: %s%n", removed, catalog.size(), catalog.get(0));

        String issued = outcome(() -> catalog.setOnLoan(1, true));
        System.out.printf("5) Выдали запись 1: %s; строка: %s%n", issued, catalog.get(1));
        String returned = outcome(() -> catalog.setOnLoan(1, false));
        System.out.printf("6) Вернули запись 1: %s; строка: %s%n", returned, catalog.get(1));

        String blank = outcome(() -> catalog.add(new Book.Input("Роман", "Толстой", " ", "1878")));
        System.out.printf("7) Пустое название: %s; записей: %d%n", blank, catalog.size());
        String noSelection = outcome(() -> catalog.remove(-1));
        System.out.printf("8) Удаление без выбора: %s; записей: %d%n", noSelection, catalog.size());
        String notANumber = outcome(() -> catalog.add(new Book.Input("Роман", "Толстой", "Воскресение", "год")));
        System.out.printf("9) Год не число: %s; записей: %d%n", notANumber, catalog.size());
    }

    private static String outcome(Runnable action) {
        try {
            action.run();
            return "успех";
        } catch (IllegalArgumentException e) {
            return "отказ — " + e.getMessage();
        }
    }
}
