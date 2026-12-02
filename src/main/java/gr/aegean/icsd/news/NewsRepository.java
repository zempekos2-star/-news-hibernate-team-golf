package gr.aegean.icsd.news;

import java.util.List;
import jakarta.persistence.EntityManager;

// Κάθε μέθοδος (method) χρησιμοποιεί τον EntityManager της τρέχουσας δοσοληψίας (transaction).
public class NewsRepository {
    public void persist(EntityManager em, News news) {
        // TODO 2a: προσθέστε την οντότητα (entity) στο περιβάλλον διατήρησης (persistence context).
        throw new UnsupportedOperationException("TODO 2a: persist");
    }

    // Η find επιστρέφει null αν δεν υπάρχει εγγραφή (record) με αυτό το αναγνωριστικό (identifier).
    public News findById(EntityManager em, Long id) {
        // TODO 2b: ανακτήστε τη News με βάση το id.
        throw new UnsupportedOperationException("TODO 2b: findById");
    }

    public long count(EntityManager em) {
        return em.createQuery("select count(n) from News n", Long.class).getSingleResult();
    }

    // Έτοιμο παράδειγμα JPQL με παράμετρο (parameter) και σαφή σειρά αποτελεσμάτων.
    public List<News> findPublished(EntityManager em) {
        return em.createQuery(
                "select n from News n where n.status = :status order by n.id", News.class)
                .setParameter("status", NewsStatus.PUBLISHED)
                .getResultList();
    }

    public List<News> searchPublishedByTitle(EntityManager em, String normalizedKeyword) {
        // TODO 3: JPQL με κατάσταση, υποσυμβολοσειρά τίτλου και ταξινόμηση.
        throw new UnsupportedOperationException("TODO 3: searchPublishedByTitle");
    }

}
