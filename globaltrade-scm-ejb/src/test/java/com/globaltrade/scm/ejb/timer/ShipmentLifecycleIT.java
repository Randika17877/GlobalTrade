package com.globaltrade.scm.ejb.timer;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.common.exception.SupplyChainRollbackException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.service.OrderProcessorLocal;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * In-container integration tests that exercise real EJB container
 * behaviour that cannot be faithfully unit-tested outside a container:
 * CMT transaction commit/rollback, persistence, and interceptor chaining
 * end to end. Deployed to a managed Payara instance via the Arquillian
 * Payara adapter declared in the module POM.
 */
@ExtendWith(ArquillianExtension.class)
class ShipmentLifecycleIT {

    @Deployment
    public static JavaArchive createDeployment() {
        return ShrinkWrap.create(JavaArchive.class, "globaltrade-scm-ejb-test.jar")
                .addPackages(true, "com.globaltrade.scm")
                .addAsManifestResource("META-INF/persistence.xml", "persistence.xml")
                .addAsManifestResource("META-INF/ejb-jar.xml", "ejb-jar.xml");
    }

    @Inject
    private ShipmentServiceLocal shipmentService;

    @Inject
    private OrderProcessorLocal orderProcessor;

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Test
    void createAndRetrieveShipment_commitsUnderContainerManagedTransaction() throws LogisticsSystemException {
        Vendor vendor = new Vendor("Pacific Rim Carriers", "ops@pacificrim.example", "Singapore");

        ShipmentDTO created = shipmentService.createShipment(
                "GT-IT-0001", "China", "Sri Lanka", vendor, LocalDateTime.now().plusDays(5));

        assertNotNull(created.getId());
        assertEquals(ShipmentStatus.CREATED, created.getStatus());

        ShipmentDTO fetched = shipmentService.findByTrackingNumber("GT-IT-0001");
        assertEquals(created.getId(), fetched.getId());
    }

    @Test
    void findByTrackingNumber_unknownTrackingNumber_throwsApplicationExceptionNotEjbException() {
        // Because LogisticsSystemException is @ApplicationException(rollback = false),
        // the container must propagate it unchanged rather than wrapping it in an EJBException.
        assertThrows(LogisticsSystemException.class,
                () -> shipmentService.findByTrackingNumber("DOES-NOT-EXIST"));
    }

    @Test
    void processOrder_invalidCustomsDeclaration_rollsBackEntireUnitOfWork() {
        Vendor vendor = new Vendor("Nordic Freight Lines", "ops@nordic.example", "Norway");
        Shipment shipment = new Shipment("GT-IT-0002", "Norway", "Sri Lanka", vendor, LocalDateTime.now().plusDays(10));
        CustomsRecord badRecord = new CustomsRecord(shipment, "", "1006.30", LocalDateTime.now().plusDays(3));

        assertThrows(SupplyChainRollbackException.class,
                () -> orderProcessor.processOrder(shipment, badRecord));

        // Nothing should have been persisted - the BMT transaction must have rolled back atomically.
        Long count = em.createQuery(
                        "SELECT COUNT(s) FROM Shipment s WHERE s.trackingNumber = :tn", Long.class)
                .setParameter("tn", "GT-IT-0002")
                .getSingleResult();
        assertEquals(0L, count);
    }
}
