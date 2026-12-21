package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.User;
import org.slf4j.Logger;


@ApplicationScoped
@Typed(UserDao.class)
public class UserDao extends AbstractDao<User, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public UserDao() {
        super(Long.class, User.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public User findUserByEmail(String emailAddress, String issuer) {
        return em.createQuery("select u from User u where u.emailAddress = :emailAddress and u.issuer = :issuer", User.class)
                .setParameter("emailAddress", emailAddress)
                .setParameter("issuer", issuer)
                .getSingleResult();
    }

    public User findUserBySubject(String issuer, String subject) {
        return em.createQuery("select u from User u where u.subject = :subject and u.issuer = :issuer", User.class)
                .setParameter("subject", subject)
                .setParameter("issuer", issuer)
                .getSingleResult();
    }
}