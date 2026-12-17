import java.io.IOException;

/**
 * Starting point of the program: creates the data store,
 * loads the fake sample data, and starts the local web server.
 *
 * Remember: everything is kept in memory only for the current run.
 */
public class Main {

    private static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

    public static void main(String[] args) {
        DataManager data = new DataManager();
        data.loadSampleData();

        try {
            new WebServer(PORT, data).start();
        } catch (IOException e) {
            System.out.println("Could not start the server: " + e.getMessage());
            System.out.println("If port " + PORT + " is busy, close the other program or change PORT in Main.java.");
        }
    }
}

