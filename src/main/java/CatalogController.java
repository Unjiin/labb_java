class CatalogController {
    private final Catalog catalog;
    private final ReadingRoomView view;

    CatalogController(Catalog catalog, ReadingRoomView view) {
        this.catalog = catalog;
        this.view = view;
    }

    void listen() {
        view.list.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            view.showSelection();
        });
        view.add.addActionListener(e ->
                perform(() -> catalog.add(view.input()), catalog.size(), "Добавлено"));
        view.edit.addActionListener(e ->
                perform(() -> catalog.edit(index(), view.input()), index(), "Изменено"));
        view.remove.addActionListener(e ->
                perform(() -> catalog.remove(index()), -1, "Удалено"));
        view.issue.addActionListener(e ->
                perform(() -> catalog.setOnLoan(index(), true), index(), "Книга выдана"));
        view.giveBack.addActionListener(e ->
                perform(() -> catalog.setOnLoan(index(), false), index(), "Книга возвращена"));
        view.refresh.addActionListener(e -> reload(index(), "Обновлено"));
        reload(-1, "Готово");
    }

    private int index() {
        return view.list.getSelectedIndex();
    }

    private void perform(Runnable operation, int selection, String message) {
        try {
            operation.run();
        } catch (IllegalArgumentException e) {
            view.status.setText(e.getMessage());
            return;
        }
        reload(selection, message);
    }

    private void reload(int selection, String message) {
        view.replaceRows(catalog.books(), selection);
        view.status.setText(message + ". Записей: " + catalog.size());
    }
}
