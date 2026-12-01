import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        if (args.length == 1 && "--selftest".equals(args[0])) {
            CatalogSelfTest.run();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            ReadingRoomView view = new ReadingRoomView();
            new CatalogController(new Catalog(), view).listen();
            view.build().setVisible(true);
        });
    }
}
