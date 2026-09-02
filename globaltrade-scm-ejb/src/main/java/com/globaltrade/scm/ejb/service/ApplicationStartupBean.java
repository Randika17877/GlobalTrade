package com.globaltrade.scm.ejb.service;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import java.util.logging.Logger;

@Singleton
@Startup
public class ApplicationStartupBean {

    private static final Logger LOGGER = Logger.getLogger(ApplicationStartupBean.class.getName());

    @EJB
    private LoginService loginService;

    @EJB
    private InventoryServiceBean inventoryService;

    @PostConstruct
    public void init() {
        LOGGER.info("[STARTUP] GlobalTrade SCM EJB Application initializing seed data and verifying subsystem readiness...");
        try {
            loginService.ensureSeedUsers();
            inventoryService.seedDatabase();
            LOGGER.info("[STARTUP] Application startup initialization complete.");
        } catch (Exception ex) {
            LOGGER.warning("[STARTUP] Application startup initialization encountered non-fatal warning: " + ex.getMessage());
        }
    }
}
