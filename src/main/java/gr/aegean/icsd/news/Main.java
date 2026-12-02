package gr.aegean.icsd.news;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class Main {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void main(String[] args) {
        System.out.println("APP_NAME=" + readAppName());
        String command = args.length == 0 ? "help" : args[0];
        if (command.equals("help")) {
            printHelp();
            return;
        }
        try (PersistenceManager database = new PersistenceManager()) {
            NewsService service = new NewsService(database);
            switch (command) {
                case "schema":
                    System.out.println("SCHEMA_READY");
                    break;
                case "seed":
                    System.out.println("SEED=" + (service.seedIfEmpty() ? "INSERTED" : "SKIPPED"));
                    System.out.println("TOTAL=" + service.count());
                    break;
                case "list":
                    List<News> published = service.getPublishedNews();
                    System.out.println("PUBLISHED_COUNT=" + published.size());
                    printJson(published);
                    break;
                case "search":
                    List<News> matches = service.searchPublishedByTitle(joinFrom(args, 1));
                    System.out.println("MATCHES=" + matches.size());
                    printJson(matches);
                    break;
                case "show":
                    News found = service.findById(requireId(args));
                    System.out.println("FOUND=" + (found != null));
                    printJson(found);
                    break;
                case "create-draft":
                    String title = args.length > 1 ? joinFrom(args, 1) : "Hibernate draft in Samos";
                    News draft = service.createDraft(title);
                    System.out.println("DRAFT_ID=" + draft.getId());
                    printJson(draft);
                    break;
                case "rename":
                    if (args.length < 3) {
                        throw new IllegalArgumentException("Usage: rename <id> <new title>");
                    }
                    News renamed = service.updateDraftTitle(requireId(args), joinFrom(args, 2));
                    System.out.println("UPDATED_ID=" + renamed.getId());
                    printJson(renamed);
                    break;
                case "rollback-demo":
                    System.out.println("ROLLBACK_OK=" + service.demonstrateRollback(requireId(args)));
                    break;
                default:
                    throw new IllegalArgumentException("Unknown command: " + command);
            }
        }
    }

    private static String joinFrom(String[] args, int start) {
        return String.join(" ", Arrays.copyOfRange(args, start, args.length));
    }

    private static Long requireId(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("An id is required.");
        }
        return Long.valueOf(args[1]);
    }

    private static void printJson(Object value) {
        System.out.println("JSON_BEGIN");
        System.out.println(GSON.toJson(value));
        System.out.println("JSON_END");
    }

    private static void printHelp() {
        System.out.println("Commands: schema, seed, list, search <keyword>, show <id>,");
        System.out.println("          create-draft [title], rename <id> <new title>, rollback-demo <id>");
        System.out.println("Run with: mvn exec:java -Dexec.args=\"seed\"");
    }

    private static String readAppName() {
        Properties settings = new Properties();
        try (InputStream input = Main.class.getResourceAsStream("/workshop.properties")) {
            if (input == null) {
                throw new IllegalStateException("Resource not found: /workshop.properties");
            }
            settings.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read workshop.properties", error);
        }
        return settings.getProperty("app.name", "News Hibernate Workshop");
    }
}
