package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.ejb.entity.User;
import com.globaltrade.scm.ejb.entity.UserType;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class LoginService {

    private static final Logger LOGGER = Logger.getLogger(LoginService.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    public void ensureSeedUsers() {
        try {
            List<User> users = em.createQuery("SELECT u FROM User u", User.class).getResultList();
            if (users.isEmpty()) {
                LOGGER.info("No users found in database. Initializing default system users...");
                UserType adminType = new UserType("SYSTEM_ADMIN");
                UserType coordType = new UserType("LOGISTICS_COORDINATOR");
                UserType customsType = new UserType("CUSTOMS_AGENT");
                UserType vendorType = new UserType("VENDOR_REPRESENTATIVE");
                UserType whType = new UserType("WAREHOUSE_MANAGER");

                em.persist(adminType);
                em.persist(coordType);
                em.persist(customsType);
                em.persist(vendorType);
                em.persist(whType);

                em.persist(new User("admin1", "password123", "admin@globaltrade.com", adminType));
                em.persist(new User("coordinator", "password123", "coordinator@globaltrade.com", coordType));
                em.persist(new User("customs_officer", "password123", "customs@globaltrade.com", customsType));
                em.persist(new User("Acme_Freight", "password123", "acme@globaltrade.com", vendorType));
                em.persist(new User("warehouse_mgr", "password123", "warehouse@globaltrade.com", whType));
                em.flush();
            }
        } catch (Exception e) {
            LOGGER.warning("Could not auto-seed users: " + e.getMessage());
        }
    }

    public Optional<User> findByUsername(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return Optional.empty();
        }
        ensureSeedUsers();
        try {
            return Optional.of(em.createQuery(
                            "SELECT u FROM User u WHERE u.username = :id OR u.email = :id", User.class)
                    .setParameter("id", identifier.trim())
                    .getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public boolean validate(String identifier, String password) {
        if (password == null) {
            return false;
        }
        return findByUsername(identifier)
                .map(user -> user.isActive() && com.globaltrade.scm.common.util.PasswordHashUtil.verifyPassword(password, user.getPassword()))
                .orElse(false);
    }

    public String validateCredentials(String identifier, String password) {
        if (password == null) return null;
        Optional<User> userOpt = findByUsername(identifier);
        if (userOpt.isPresent() && userOpt.get().isActive()) {
            User u = userOpt.get();
            if (com.globaltrade.scm.common.util.PasswordHashUtil.verifyPassword(password, u.getPassword())) {
                return u.getUserType() != null ? u.getUserType().getName() : "LOGISTICS_COORDINATOR";
            }
        }
        return null;
    }

    public Set<String> getRoles(String identifier) {
        return findByUsername(identifier)
                .map(user -> user.getUserType() != null ? Set.of(user.getUserType().getName()) : Collections.<String>emptySet())
                .orElse(Collections.emptySet());
    }
}
