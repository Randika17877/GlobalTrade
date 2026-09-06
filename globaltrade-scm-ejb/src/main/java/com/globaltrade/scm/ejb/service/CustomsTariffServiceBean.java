package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.interceptor.LogisticsAuditInterceptor;

import jakarta.annotation.Resource;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.interceptor.Interceptors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
@Interceptors(LogisticsAuditInterceptor.class)
public class CustomsTariffServiceBean {

    private static final Logger LOGGER = Logger.getLogger(CustomsTariffServiceBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    @EJB
    private AsyncAuditLoggerBean auditLogger;

    private static final Map<String, Double> HS_DUTY_RATES = new HashMap<>() {{
        put("84", 3.5);
        put("85", 2.5);
        put("61", 12.0);
        put("62", 11.5);
        put("87", 4.5);
        put("30", 0.0);
        put("90", 0.0);
        put("22", 8.0);
        put("02", 15.0);
    }};

    private static final Map<String, Double> COUNTRY_SURCHARGES = new HashMap<>() {{
        put("CHINA", 7.5);
        put("RUSSIA", 25.0);
        put("USA", 0.0);
        put("GERMANY", 0.0);
        put("INDIA", 2.0);
        put("JAPAN", 0.0);
    }};

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    @RolesAllowed({"LOGISTICS_COORDINATOR", "CUSTOMS_AGENT", "SYSTEM_ADMIN"})
    public BigDecimal calculateImportDuty(String declarationNumber, BigDecimal cargoValueUSD)
            throws LogisticsSystemException {

        CustomsRecord record = findCustomsRecord(declarationNumber);
        String hsCode = record.getTariffCode();
        String originCountry = record.getShipment().getOriginCountry().toUpperCase();

        String hsChapter = hsCode != null && hsCode.length() >= 2 ? hsCode.substring(0, 2) : "00";
        double baseRate = HS_DUTY_RATES.getOrDefault(hsChapter, 5.0);

        double countrySurcharge = COUNTRY_SURCHARGES.getOrDefault(originCountry, 0.0);
        double totalRate = baseRate + countrySurcharge;

        BigDecimal duty = cargoValueUSD
                .multiply(BigDecimal.valueOf(totalRate / 100.0))
                .setScale(2, RoundingMode.HALF_UP);

        LOGGER.log(Level.INFO,
                "[CUSTOMS] Duty calc for ''{0}'': HS={1}, baseRate={2}%, surcharge={3}%, duty=USD{4}",
                new Object[]{declarationNumber, hsCode, baseRate, countrySurcharge, duty});

        return duty;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @RolesAllowed({"CUSTOMS_AGENT", "SYSTEM_ADMIN"})
    public void issueClearance(String declarationNumber, String inspectorNotes)
            throws LogisticsSystemException {

        boolean isAgent = sessionContext.isCallerInRole("CUSTOMS_AGENT");
        boolean isAdmin = sessionContext.isCallerInRole("SYSTEM_ADMIN");

        if (!isAgent && !isAdmin) {
            String caller = sessionContext.getCallerPrincipal().getName();
            LOGGER.log(Level.WARNING,
                    "[CUSTOMS][SECURITY] Clearance rejected for principal ''{0}'': insufficient authority.",
                    caller);
            throw new SecurityException("Customs clearance may only be issued by CUSTOMS_AGENT or SYSTEM_ADMIN.");
        }

        CustomsRecord record = findCustomsRecord(declarationNumber);

        if (record.isCleared()) {
            throw new LogisticsSystemException("ALREADY_CLEARED",
                    "Declaration '" + declarationNumber + "' has already been cleared on "
                            + record.getClearanceDate() + ".");
        }

        record.setCleared(true);
        record.setClearanceDate(LocalDateTime.now());
        if (inspectorNotes != null && !inspectorNotes.isBlank()) {
            record.setNotes(inspectorNotes);
        }

        Shipment shipment = record.getShipment();
        if (shipment != null) {
            shipment.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.CUSTOMS_CLEARED);
        }

        String principal = sessionContext.getCallerPrincipal().getName();
        LOGGER.log(Level.INFO,
                "[CUSTOMS] Declaration ''{0}'' cleared by principal ''{1}'' at {2}.",
                new Object[]{declarationNumber, principal, LocalDateTime.now()});
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void processHoldTimeout(String declarationNumber) {
        try {
            CustomsRecord record = findCustomsRecord(declarationNumber);
            if (!record.isCleared()) {
                if (record.getNotes() == null) {
                    record.setNotes("AUTO: Customs deadline elapsed — escalated to EXCEPTION status.");
                }
                Shipment shipment = record.getShipment();
                if (shipment != null) {
                    shipment.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.EXCEPTION);
                    LOGGER.log(Level.WARNING,
                            "[CUSTOMS][TIMER] Shipment ''{0}'' escalated to EXCEPTION: customs deadline elapsed.",
                            shipment.getTrackingNumber());
                }
            }
        } catch (LogisticsSystemException ex) {
            LOGGER.log(Level.WARNING,
                    "[CUSTOMS][TIMER] Hold timeout for unknown declaration ''{0}'': {1}",
                    new Object[]{declarationNumber, ex.getMessage()});
        }
    }

    private CustomsRecord findCustomsRecord(String declarationNumber) throws LogisticsSystemException {
        try {
            return em.createNamedQuery("CustomsRecord.findByDeclarationNumber", CustomsRecord.class)
                    .setParameter("declarationNumber", declarationNumber)
                    .getSingleResult();
        } catch (NoResultException ex) {
            throw new LogisticsSystemException("CUSTOMS_RECORD_NOT_FOUND",
                    "No customs record found with declaration number '" + declarationNumber + "'.", ex);
        }
    }
}
