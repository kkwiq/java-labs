import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Lab10App {

    private static final Logger logger = Logger.getLogger(Lab10App.class.getName());
    private static ResourceBundle bundle;

   private static void setupLogger() {
        try {
            Locale.setDefault(Locale.ENGLISH);

            logger.setUseParentHandlers(false);
            logger.setLevel(Level.FINE);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            consoleHandler.setEncoding("UTF-8");
            logger.addHandler(consoleHandler);

            FileHandler fileHandler = new FileHandler("app_log.txt", true);
            fileHandler.setLevel(Level.INFO);
            fileHandler.setEncoding("UTF-8");
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);

        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    private static void loadLanguage(Locale locale) {
        String lang = locale.getLanguage();
        String resourcePath = "resources/location/messages_" + lang + ".properties";
        try (InputStream stream = Lab10App.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream != null) {
                bundle = new PropertyResourceBundle(new InputStreamReader(stream, StandardCharsets.UTF_8));
                logger.info("Loaded resource bundle: " + resourcePath);
            } else {
                bundle = ResourceBundle.getBundle("resources.location.messages", locale);
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading language bundle", e);
        }
    }

    public static void main(String[] args) {
                setupLogger();
        loadLanguage(Locale.ENGLISH);

        logger.fine("DEBUG: Application main loop initialized (this message will NOT reach console or file).");
        logger.info("Application started successfully.");

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        boolean running = true;

        while (running) {
            System.out.println("\n" + bundle.getString("menu.title"));
            System.out.println(bundle.getString("menu.option1"));
            System.out.println(bundle.getString("menu.option2"));
            System.out.println(bundle.getString("menu.option3"));
            System.out.println(bundle.getString("menu.exit"));
            System.out.print(bundle.getString("menu.prompt"));

            String choice = scanner.nextLine().trim();
            logger.fine("DEBUG: User entered menu choice: " + choice);

            switch (choice) {
                case "1":
                    logger.info("User selected option 1: Text analysis.");
                    System.out.print(bundle.getString("input.text"));
                    String text = scanner.nextLine();

                    if (text.trim().isEmpty()) {
                        logger.warning("Empty string provided by user during text analysis.");
                        System.out.println(bundle.getString("warn.empty"));
                    } else {
                        int wordCount = text.trim().split("\\s+").length;
                        int length = text.length();
                        logger.info("Text analyzed successfully. Words: " + wordCount + ", Length: " + length);
                        System.out.println(bundle.getString("result.words") + wordCount);
                        System.out.println(bundle.getString("result.length") + length);
                    }
                    break;

                case "2":
                    logger.info("User selected option 2: File read simulation.");
                    try {
                        Scanner fileScanner = new Scanner(new File("non_existent_data.txt"));
                        fileScanner.close();
                    } catch (FileNotFoundException e) {
                        logger.log(Level.SEVERE, "Critical I/O error: target file 'non_existent_data.txt' does not exist!", e);
                        System.out.println(bundle.getString("error.file"));
                    }
                    break;

                case "3":
                    logger.info("User selected option 3: Language switch.");
                    System.out.print(bundle.getString("lang.prompt"));
                    String langChoice = scanner.nextLine().trim();
                    if ("2".equals(langChoice)) {
                        loadLanguage(Locale.GERMAN);
                    } else {
                        loadLanguage(Locale.ENGLISH);
                    }
                    System.out.println(bundle.getString("lang.changed"));
                    break;

                case "0":
                    logger.info("User exited the application.");
                    System.out.println(bundle.getString("exit.msg"));
                    running = false;
                    break;

                default:
                    logger.warning("Invalid menu option entered: " + choice);
                    break;
            }
        }
        scanner.close();
    }
}