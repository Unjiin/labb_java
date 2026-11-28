import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = build();
            System.out.println("Челышкин Павел, группа 3825Б1Прпп2");
            printTree(frame.getContentPane(), 0);
            frame.setVisible(true);
        });
    }

    /*
     * BorderLayout отдаёт свободное место списку, сохраняя форму справа и строку состояния снизу.
     * FlowLayout располагает кнопки панели инструментов слева в один ряд.
     * GridLayout выравнивает четыре пары подписей и полей, а BoxLayout собирает кнопки формы в колонку.
     * Правая панель держит форму над колонкой с помощью BorderLayout.
     */
    static JFrame build() {
        JFrame frame = new JFrame("Читальный зал");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        root.add(toolbar(), BorderLayout.NORTH);
        root.add(center(), BorderLayout.CENTER);
        root.add(side(), BorderLayout.EAST);
        root.add(status(), BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private static JPanel toolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bar.add(new JButton("Выдать"));
        bar.add(new JButton("Вернуть"));
        bar.add(new JButton("Обновить"));
        return bar;
    }

    private static JScrollPane center() {
        String[] books = {
                "Лем — Солярис", "Булгаков — Мастер и Маргарита",
                "Стругацкие — Пикник на обочине", "Кристи — Убийство в Восточном экспрессе",
                "Толстой — Анна Каренина", "Конан Дойл — Собака Баскервилей",
                "Брэдбери — 451 градус по Фаренгейту", "Кристи — Загадка Эндхауза"
        };
        JScrollPane scroll = new JScrollPane(new JList<>(books));
        scroll.setPreferredSize(new Dimension(330, 190));
        return scroll;
    }

    private static JPanel side() {
        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Карточка книги"));
        for (String label : new String[]{"Жанр:", "Автор:", "Название:", "Год:"}) {
            form.add(new JLabel(label));
            form.add(new JTextField(12));
        }

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.add(new JButton("Добавить"));
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(new JButton("Изменить"));
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(new JButton("Удалить"));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(form, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }

    private static JLabel status() {
        return new JLabel("Готово. Записей: 8");
    }

    static void printTree(Component c, int depth) {
        String name = c.getClass().getSimpleName();
        if (c instanceof JPanel panel) {
            System.out.println("  ".repeat(depth) + name + " [" + panel.getLayout().getClass().getSimpleName() + "]");
            for (Component child : panel.getComponents()) {
                printTree(child, depth + 1);
            }
        } else {
            System.out.println("  ".repeat(depth) + name);
            if (c instanceof JScrollPane scroll) {
                printTree(scroll.getViewport().getView(), depth + 1);
            }
        }
    }
}
