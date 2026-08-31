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

/**
 * Customs tariff calculation and trade clearance engine.
 * <p>
 * <b>Security architecture:</b>
 * <ul>
 *   <li>Tariff calculation ({@link #calculateImportDuty}) is accessible to
 *       both {@code LOGISTICS_COORDINATOR} and {@code CUSTOMS_AGENT} roles
 *       — coordinators need to estimate clearance costs when planning
 *       shipments, but only agents can issue an <em>official</em> release.</li>
 *   <li>The official clearance issuance ({@link #issueClearance}) uses
 *       <b>programmatic security</b> via {@code SessionContext.isCallerInRole()}
 *       in addition to {@code @RolesAllowed}, demonstrating the EJB
 *       assignment's requirement for both declarative <em>and</em>
 *       programmatic authorization paths.</li>
 *   <li>Programmatic check rationale: a future requirement may need
 *       "CUSTOMS_AGENT but only for their assigned origin region" or other
 *       data-dependent scoping that cannot be expressed with pure declarative
 *       {@code @RolesAllowed} annotations.</li>
 * </ul>
 * <p>
 * <b>Tariff calculation methodology:</b> Based on a simplified version of
 * the Harmonized System (HS Code) classification with per-origin country
 * duty rates. A real deployment would integrate with a tariff database or
 * government trade API.
 */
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

    /**
     * Simulated HS tariff rates by chapter (first 2 digits of HS code).
     * Key = HS chapter prefix, Value = duty rate percentage.
     */
    private static final Map<String, Double> HS_DUTY_RATES = new HashMap<>() {{
        put("84", 3.5);   // Machinery
        put("85", 2.5);   // Electrical equipment
        put("61", 12.0);  // Knitted/crocheted clothing
        put("62", 11.5);  // Woven clothing
        put("87", 4.5);   // Vehicles
        put("30", 0.0);   // Pharmaceuticals (duty-free)
        put("90", 0.0);   // Medical instruments (duty-free)
        put("22", 8.0);   // Beverages
        put("02", 15.0);  // Meat products
    }};

    /**
     * Country-specific surcharge rates (on top of HS duty).
     * Used to simulate preferential trade agreements (e.g. FTAs).
     */
    private static final Map<String, Double> COUNTRY_SURCHARGES = new HashMap<>() {{
        put("CHINA", 7.5);       // Trade adjustment tariff
        put("RUSSIA", 25.0);     // Sanctions-related surcharge
        put("USA", 0.0);         // FTA partner, no surcharge
        put("GERMANY", 0.0);     // EU partner, no surcharge
        put("INDIA", 2.0);       // Emerging market standard surcharge
        put("JAPAN", 0.0);       // FTA partner
    }};

    /**
     * Calculates import tariff duty for a customs record based on
     * its HS code and origin/destination country pair.
     * <p>
     * Accessible to both LOGISTICS_COORDINATOR and CUSTOMS_AGENT.
     *
     * @param declarationNumber Customs declaration to calculate duty for.
     * @return Calculated duty amount as a BigDecimal.
     * @throws LogisticsSystemException if the declaration is not found.
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    @RolesAllowed({"LOGISTICS_COORDINATOR", "CUSTOMS_AGENT", "SYSTEM_ADMIN"})
    public BigDecimal calculateImportDuty(String declarationNumber, BigDecimal cargoValueUSD)
            throws LogisticsSystemException {

        CustomsRecord record = findCustomsRecord(declarationNumber);
        String hsCode = record.getTariffCode();
        String originCountry = record.getShipment().getOriginCountry().toUpperCase();

        // Look up HS chapter duty rate (first 2 digits of the HS code)
        String hsChapter = hsCode != null && hsCode.length() >= 2 ? hsCode.substring(0, 2) : "00";
        double baseRate = HS_DUTY_RATES.getOrDefault(hsChapter, 5.0); // default 5%

        // Apply country surcharge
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

    /**
     * Issues an official customs clearance for a declaration.
     * <p>
     * <b>Programmatic security:</b> In addition to the {@code @RolesAllowed}
     * annotation enforcing that only {@code CUSTOMS_AGENT} or
     * {@code SYSTEM_ADMIN} can reach this method, the implementation uses
     * {@code sessionContext.isCallerInRole()} to enforce that a
     * {@code LOGISTICS_COORDINATOR} who was incorrectly granted access
     * cannot issue a clearance (defence-in-depth pattern). The inner check
     * also enables composable logic, e.g. "CUSTOMS_AGENT can only clear
     * declarations from their assigned region", which cannot be expressed
     * declaratively.
     *
     * @param declarationNumber Declaration to clear.
     * @param inspectorNotes    Notes by the clearing officer.
     * @throws LogisticsSystemException  if the declaration is not found or is already cleared.
     * @throws SecurityException         if the caller does not have the CUSTOMS_AGENT role.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @RolesAllowed({"CUSTOMS_AGENT", "SYSTEM_ADMIN"})
    public void issueClearance(String declarationNumber, String inspectorNotes)
            throws LogisticsSystemException {

        // ── Programmatic secondary authorization check ────────────────────────
        // Demonstrates that declarative @RolesAllowed and programmatic
        // isCallerInRole() can be combined for defence-in-depth.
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

        // Update associated shipment status to CUSTOMS_CLEARED
        Shipment shipment = record.getShipment();
        if (shipment != null) {
            shipment.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.CUSTOMS_CLEARED);
        }

        String principal = sessionContext.getCallerPrincipal().getName();
        LOGGER.log(Level.INFO,
                "[CUSTOMS] Declaration ''{0}'' cleared by principal ''{1}'' at {2}.",
                new Object[]{declarationNumber, principal, LocalDateTime.now()});
    }

    /**
     * Processes a customs hold timeout: transitions declaration to HELD status
     * and flags the associated shipment as EXCEPTION.
     * <p>
     * Called by the programmatic customs deadline timer in
     * {@code ShipmentTrackingTimerBean} when the clearance deadline elapses.
     */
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

    // ─── Private helpers ─────────────────────────────────────────────────────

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
