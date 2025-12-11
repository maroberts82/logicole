package logicole.servers.finance.business;

import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.request.RequestGroupProcessing;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.PurchaseCardRegisterDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class PurchaseCardRegisterManager extends BaseManager {
    public static final String ERROR_MESSAGE = "Failed to create! Missing";

    @Inject
    private PurchaseCardRegisterDao purchaseCardRegisterDao;

    public PurchaseCardRegister createPurchaseCardRegister(PurchaseCardRegister purchaseCardRegister) {
        StringBuilder errMsg = new StringBuilder(ERROR_MESSAGE);

        // Validate required fields
        if (!validateRequiredFieldsForPCRegister(purchaseCardRegister, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }

        return purchaseCardRegisterDao.insert(purchaseCardRegister);
    }

    private boolean validateRequiredFieldsForPCRegister(PurchaseCardRegister purchaseCardRegister, StringBuilder errMsg) {
        boolean isValid = true;
        if (null == purchaseCardRegister.orderTypeCode) {
            errMsg.append("Order Type Code is required");
            isValid = false;
        }

        if (null == purchaseCardRegister.purchaseCardRef && !StringUtil.isEmptyOrNull(purchaseCardRegister.purchaseCardRef.id)) {
            errMsg.append("Purchase Card Name");
            isValid = false;
        }

        if (null == purchaseCardRegister.reconciledTotal) {
            errMsg.append("Reconciled Total is required");
            isValid = false;
        }

        if (null == purchaseCardRegister.outstandingTotal) {
            errMsg.append("Outstanding Total is required");
            isValid = false;
        }

        return isValid;
    }

    public PurchaseCardRegister getPurchaseCardRegisterById(String id) {
        return purchaseCardRegisterDao.findById(id);
    }

    public List<PurchaseCardRegister> getPurchaseCardRegisterByRef(PurchaseCardRef purchaseCardRef) {
        return purchaseCardRegisterDao.findAvailablePCRegisterByCardRef(purchaseCardRef);
    }

    public void persistRegister(RequestGroupProcessing requestGroupProcessing) {
        RequestGroup requestGroup = requestGroupProcessing.requestGroup;
        if (requestGroup.orderInformationRef == null) {
            throw new ApplicationException(ERROR_MESSAGE + " order information.");
        }
        if (requestGroup.orderInformationRef.sellerRef == null) {
            throw new ApplicationException(ERROR_MESSAGE + " seller information.");
        }
        if (requestGroup.orderInformationRef.callNumber == null) {
            throw new ApplicationException(ERROR_MESSAGE + " call number.");
        }

        OrderDTO order = requestGroupProcessing.order;
        PurchaseCardRegister register = null;
        if (requestGroup.orderInformationRef != null && requestGroup.orderInformationRef.id != null) {
            register = purchaseCardRegisterDao.findByOrderId(requestGroup.orderInformationRef.id);
        }

        if (register == null) { //insert
            PurchaseCardRegister newRegister = new PurchaseCardRegister();
            newRegister.purchaseCardRef = requestGroup.purchaseCardRef;
            newRegister.outstandingTotal = requestGroup.getTotal();
            newRegister.orderInformationRef = requestGroup.orderInformationRef;
            newRegister.sellerRef = requestGroup.orderInformationRef.sellerRef;
            newRegister.callNumber = requestGroup.orderInformationRef.callNumber;
            newRegister.orderDate = new Date();
            purchaseCardRegisterDao.insert(newRegister);
        } else { //update
            register.outstandingTotal = register.outstandingTotal.add(requestGroup.getTotal());
            purchaseCardRegisterDao.update(register);
        }
    }

    public void updateOrderInformationRef(OrderInformationRef orderInformationRef) {
         purchaseCardRegisterDao.updateOrderInformationRef(orderInformationRef);
    }

}
