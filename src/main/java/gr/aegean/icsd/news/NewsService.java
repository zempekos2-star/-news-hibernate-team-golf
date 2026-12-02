package gr.aegean.icsd.news;

import java.util.List;
import java.util.Locale;

public class NewsService {
    private final PersistenceManager database;
    private final NewsRepository repository = new NewsRepository();

    public NewsService(PersistenceManager database) {
        this.database = database;
    }

    // Γίνεται μόνο με την εντολή (command) seed. Δεν προσθέτουμε δεδομένα σε κάθε εκτέλεση (execution).
    public boolean seedIfEmpty() {
        return database.inTransaction(em -> {
            if (repository.count(em) != 0) {
                return false;
            }
            for (News news : SampleData.createNews()) {
                repository.persist(em, news);
            }
            return true;
        });
    }

    public long count() {
        return database.inTransaction(em -> repository.count(em));
    }

    public News findById(Long id) {
        return database.inTransaction(em -> repository.findById(em, id));
    }

    public List<News> getPublishedNews() {
        return database.inTransaction(em -> repository.findPublished(em));
    }

    public List<News> searchPublishedByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        return database.inTransaction(em -> repository.searchPublishedByTitle(em, normalizedKeyword));
    }

    public News createDraft(String title) {
        String checkedTitle = checkTitle(title);
        return database.inTransaction(em -> {
            News news = new News(checkedTitle,
                    "A draft created during the Hibernate workshop.",
                    List.of(Category.TECHNOLOGY), NewsStatus.DRAFT);
            repository.persist(em, news);
            return news;
        });
    }

    public News updateDraftTitle(Long id, String title) {
        String checkedTitle = checkTitle(title);
        return database.inTransaction(em -> {
            // TODO 4: ανάκτηση, έλεγχος ύπαρξης και DRAFT, αλλαγή τίτλου.
            throw new UnsupportedOperationException("TODO 4: updateDraftTitle");
        });
    }

    // Προαιρετική επίδειξη: η εξαίρεση (exception) ενεργοποιεί το rollback του helper.
    public boolean demonstrateRollback(Long id) {
        News before = findById(id);
        if (before == null || before.getStatus() != NewsStatus.DRAFT) {
            throw new IllegalArgumentException("Rollback demo needs an existing DRAFT news item.");
        }
        String originalTitle = before.getTitle();
        try {
            database.inTransaction(em -> {
                News news = repository.findById(em, id);
                news.setTitle("This title must be rolled back");
                em.flush(); // Ακόμη και αφού σταλεί UPDATE, η δοσοληψία μπορεί να αναιρεθεί.
                throw new IllegalStateException("DEMO_ROLLBACK");
            });
            throw new IllegalStateException("Demo transaction unexpectedly committed.");
        } catch (IllegalStateException error) {
            if (!"DEMO_ROLLBACK".equals(error.getMessage())) {
                throw error;
            }
        }
        return originalTitle.equals(findById(id).getTitle());
    }

    private static String checkTitle(String title) {
        if (title == null || title.isBlank() || title.trim().length() > 200) {
            throw new IllegalArgumentException("Title must contain 1 to 200 characters.");
        }
        return title.trim();
    }

}
