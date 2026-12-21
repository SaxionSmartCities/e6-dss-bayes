package nl.saxion.e6.dss.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;
import nl.saxion.e6.dss.domain.User;
import nl.saxion.e6.dss.repository.UserDao;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.Optional;


/**
 * Application-scoped service for the management of the Users.
 *
 * @author Jaap Reitsma
 *
 */

@ApplicationScoped
@Transactional
//@Logging
public class UserService implements Serializable {
    @Serial
    private static final long serialVersionUID = -3160993096687246244L;
    public static final Integer MAX_RESULTS = 1000;

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private UserDao userDao;

    public User syncUser(User user) {
        try {
            var dbUser = userDao.findUserBySubject(user.getIssuer(), user.getSubject());
            dbUser.setEmailAddress(user.getEmailAddress());
            return dbUser;
        } catch (NoResultException e) {
            return createUser(user);
        }
    }

    public Optional<User> findUserBySubject(String issuer, String subject) {
        User user;
        try {
            user = userDao.findUserBySubject(issuer, subject);
        } catch (NoResultException e) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    private User createUser(User user) {
        if (user.getId() != null) {
            throw new IllegalStateException("Attempt to overwrite existing user: " + user.getId());
        }
        return userDao.save(user);
    }

}
