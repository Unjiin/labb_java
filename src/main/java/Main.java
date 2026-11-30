public class Main {
    public static void main(String[] args) {
        if (args.length == 1 && "--selftest".equals(args[0])) {
            CatalogSelfTest.run();
        }
    }
}
