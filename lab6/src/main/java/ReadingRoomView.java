import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

class ReadingRoomView {
    private final DefaultListModel<Book> rows = new DefaultListModel<>();
    final JList<Book> list = new JList<>(rows);
    final JButton issue = new JButton("Выдать");
    final JButton giveBack = new JButton("Вернуть");
    final JButton refresh = new JButton("Обновить");
    final JButton add = new JButton("Добавить");
    final JButton edit = new JButton("Изменить");
    final JButton remove = new JButton("Удалить");
    final JLabel status = new JLabel();

    private final JTextField genre = new JTextField(12);
    private final JTextField author = new JTextField(12);
    private final JTextField title = new JTextField(12);
    private final JTextField year = new JTextField(12);

    JFrame build() {
        JFrame frame = new JFrame("Читальный зал");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        root.add(toolbar(), BorderLayout.NORTH);
        root.add(center(), BorderLayout.CENTER);
        root.add(side(), BorderLayout.EAST);
        root.add(status, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private JPanel toolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bar.add(issue);
        bar.add(giveBack);
        bar.add(refresh);
        return bar;
    }

    private JScrollPane center() {
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(330, 190));
        return scroll;
    }

    private JPanel side() {
        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Карточка книги"));
        form.add(new JLabel("Жанр:"));
        form.add(genre);
        form.add(new JLabel("Автор:"));
        form.add(author);
        form.add(new JLabel("Название:"));
        form.add(title);
        form.add(new JLabel("Год:"));
        form.add(year);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.add(add);
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(edit);
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(remove);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(form, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }

    Book.Input input() {
        return new Book.Input(genre.getText(), author.getText(), title.getText(), year.getText());
    }

    void replaceRows(List<Book> books, int selection) {
        rows.clear();
        rows.addAll(books);
        list.setSelectedIndex(selection);
        if (selection >= 0) {
            list.ensureIndexIsVisible(selection);
        }
        showSelection();
    }

    void showSelection() {
        Book book = list.getSelectedValue();
        boolean selected = book != null;
        for (JButton button : List.of(issue, giveBack, edit, remove)) {
            button.setEnabled(selected);
        }
        genre.setText(selected ? book.genre() : "");
        author.setText(selected ? book.author() : "");
        title.setText(selected ? book.title() : "");
        year.setText(selected ? Integer.toString(book.year()) : "");
    }
}
