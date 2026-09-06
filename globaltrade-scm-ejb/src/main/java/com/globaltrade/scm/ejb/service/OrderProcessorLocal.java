package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.SupplyChainRollbackException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import jakarta.ejb.Local;

@Local
public interface OrderProcessorLocal {

    Long processOrder(Shipment shipment, CustomsRecord customsRecord) throws SupplyChainRollbackException;
}
