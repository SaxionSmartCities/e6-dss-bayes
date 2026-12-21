package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A User.
 */
@Entity
@NamedEntityGraph(
        name = User.DEFAULT_GRAPH
)
@Table(name = "dss_user", // Postres does not want a 'user' table.
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_issuer_email", columnNames = {"issuer", "email_address"}),
                @UniqueConstraint(name = "unique_issuer_subject", columnNames = {"issuer", "subject"})
        })
@Vetoed
@SequenceGenerator(name = "user_sg", sequenceName = "user_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class User extends AbstractIdentifiable<Long> implements Serializable {
    @Serial
    private static final long serialVersionUID = -9058584216078884144L;

    public static final String DEFAULT_GRAPH = "user-default-graph";

    /**
     * The internal user id.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_sg")
    private Long id;

    /**
     * The email address lower case.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "email_address")
    private String emailAddress;

    /**
     * The issuer of the user id.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "subject")
    private String subject;

    /**
     * The issuer of the user id.
     */
    @NotNull
    @Size(max = 128)
    @Column(name = "issuer")
    private String issuer;
    /**
     * Creation time of the user.
     */
    @NotNull
    @Column(name = "creation_time")
    private Instant creationTime;

    public User() {
        this.creationTime = Instant.now();
    }

    public User(String issuer, String subject, String emailAddress) {
        this();
        this.issuer = issuer;
        this.subject = subject;
        this.emailAddress = emailAddress.toLowerCase();
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public Instant getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(Instant creationTime) {
        this.creationTime = creationTime;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public String toString() {
        return "User{" + id +
                ", " + issuer +
                ", " + subject +
                ", " + emailAddress +
                '}';
    }
}