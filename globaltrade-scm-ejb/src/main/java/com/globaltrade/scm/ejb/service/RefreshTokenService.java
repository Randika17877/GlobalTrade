package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.ejb.entity.RefreshToken;
import com.globaltrade.scm.ejb.entity.User;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class RefreshTokenService {

    private static final long REFRESH_TOKEN_VALIDITY_DAYS = 7;

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    public RefreshToken create(String username) {
        String token = UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");

        Instant expiry = Instant.now().plusSeconds(REFRESH_TOKEN_VALIDITY_DAYS * 24 * 3600);
        RefreshToken rt = new RefreshToken(token, username, expiry);

        try {
            List<User> users = em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getResultList();
            if (!users.isEmpty()) {
                rt.setUser(users.get(0));
            }
        } catch (Exception ignored) {}

        em.persist(rt);
        em.flush();
        return rt;
    }

    public Optional<RefreshToken> findValid(String token) {
        return em.createNamedQuery("RefreshToken.findByValidToken", RefreshToken.class)
                .setParameter("token", token)
                .setParameter("now", Instant.now())
                .getResultStream()
                .findFirst();
    }

    public void deleteToken(String token) {
        em.createNamedQuery("RefreshToken.deleteToken")
                .setParameter("token", token)
                .executeUpdate();
        em.flush();
    }
}
