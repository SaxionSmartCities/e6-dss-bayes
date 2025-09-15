package nl.saxion.e6.dss.service;

import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import nl.saxion.e6.dss.utils.Logging;
import org.slf4j.Logger;


/**
 * Stateless bean for the management of the Residences.
 * <p>
 * TODO: Security
 *
 * @author Jaap Reitsma
 *
 */

@Stateless
@Logging
@DeclareRoles({"user"})
@RolesAllowed({"user"})
public class ResidenceService {
    public static final Integer MAX_RESULTS = 10;

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private Validator validator;

    @Resource
    protected SessionContext sessionContext;

}
