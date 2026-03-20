package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A device brand, e.g. Miele, Siemens.
 */
@Entity
@NamedEntityGraph(
        name = User.DEFAULT_GRAPH
)
@Table(name = "dss_user", // Postres does not want a 'user' table.
        uniqueConstraints = {
                @UniqueConstraint(name = "cs_name_unique", columnNames = {"email_address", "issuer"})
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

    public User(String emailAddress, String issuer) {
        this();
        this.emailAddress = emailAddress.toLowerCase();
        this.issuer = issuer;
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

    @Override
    public String toString() {
        return "User{" + id +
                ", " + emailAddress +
                ", " + issuer +
                '}';
    }
}