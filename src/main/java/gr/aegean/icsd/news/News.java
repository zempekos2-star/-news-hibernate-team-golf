package gr.aegean.icsd.news;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

// TODO 1a: δηλώστε ότι η News είναι οντότητα (entity).
@Table(name = "news")
public class News {
    // TODO 1b: πρωτεύον κλειδί (primary key) και αυτόματη παραγωγή με IDENTITY.
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String content;

    // Έτοιμη αντιστοίχιση της υπάρχουσας λίστας (list) τιμών απαρίθμησης (enumeration, enum), όχι σχέση δύο οντοτήτων.
    // EAGER: οι λίγες κατηγορίες είναι διαθέσιμες και μετά το κλείσιμο του EntityManager.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "news_categories", joinColumns = @JoinColumn(name = "news_id"))
    @OrderColumn(name = "category_order")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private List<Category> categories = new ArrayList<>();

    // TODO 1c: αποθήκευση του status ως κείμενο.
    @Column(nullable = false, length = 20)
    private NewsStatus status;

    // Το Hibernate χρειάζεται προσβάσιμο δομητή (constructor) χωρίς παραμέτρους (parameters).
    protected News() {
    }

    // Τα αναγνωριστικά (identifier) παράγονται πλέον από τη βάση.
    public News(String title, String content, List<Category> categories, NewsStatus status) {
        this.title = title;
        this.content = content;
        this.categories = new ArrayList<>(categories);
        this.status = status;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public List<Category> getCategories() { return List.copyOf(categories); }
    public NewsStatus getStatus() { return status; }
    public void setTitle(String title) { this.title = title; }
}
