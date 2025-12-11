package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.management.MELossRequest;
import logicole.common.datamodels.asset.management.TransactionReason;
import logicole.common.datamodels.asset.management.TransactionReasonRef;
import logicole.common.datamodels.finance.referencedata.SalesCodeType;
import logicole.common.general.exception.ValidationException;
import logicole.gateway.services.asset.MedicalEquipmentService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class MedicalEquipmentLossValidator {

    @Inject
    MedicalEquipmentService medicalEquipmentService;

    private List<String> errors = new ArrayList<>();

    public MELossRequest validate(MELossRequest meLossRequest) {
        this.errors.clear();
        if (Objects.isNull(meLossRequest.ids) || meLossRequest.ids.isEmpty()) {
            this.errors.add("Medical Equipment IDs are required");
        }
        meLossRequest.transactionReasonRef = validateTransactionReason(meLossRequest.transactionReasonRef);
        meLossRequest.receivingAgency = validateReceivingAgency(meLossRequest.receivingAgency);
        if (Objects.isNull(meLossRequest.formNumber)) {
            this.errors.add("Form Number is required");
        }
        if (!this.errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
        return meLossRequest;
    }

    private TransactionReasonRef validateTransactionReason(TransactionReasonRef transactionReasonRef) {
        if (Objects.isNull(transactionReasonRef) || Objects.isNull(transactionReasonRef.id)) {
            this.errors.add("Transaction Reason is required");
        } else {
            TransactionReason transactionReason = medicalEquipmentService.getTransactionReasonById(transactionReasonRef.id);
            if (Objects.isNull(transactionReason)) {
                this.errors.add("Invalid Transaction Reason");
            } else {
                return transactionReason.getRef();
            }
        }
        return null;
    }

    private SalesCodeType validateReceivingAgency(SalesCodeType receivingAgency) {
        if (Objects.isNull(receivingAgency) || Objects.isNull(receivingAgency.getId())) {
            this.errors.add("Receiving Agency is required");
        } else {
            List<SalesCodeType> receivingAgencies = medicalEquipmentService.getReceivingAgencies();
            SalesCodeType validReceivingAgency = receivingAgencies.stream()
                    .filter(agency -> agency.getId().equals(receivingAgency.getId())).findFirst().orElse(null);
            if (Objects.isNull(validReceivingAgency)) {
                this.errors.add("Invalid Receiving Agency");
            } else {
                return validReceivingAgency;
            }
        }
        return null;
    }
}
