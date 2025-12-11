package logicole.gateway.services.finance.workflow.validator;

import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.common.general.util.string.StringUtil;
import logicole.common.general.exception.ValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("PurchaseCardApprovalCreateValidationValidator")
public class PurchaseCardApprovalCreateValidationValidator implements IWorkflowValidator<PurchaseCard> {
    @Override
    public void validate(WorkflowState workflowState, PurchaseCard purchaseCard) {
        if(StringUtil.isBlankOrNull(purchaseCard.cardNumber)) {
            throw new ValidationException("CardNumber is required; ");
        }

        if(StringUtil.isBlankOrNull(purchaseCard.confirmCardNumber)) {
            throw new ValidationException("ConfirmCardNumber is required; ");
        }

        if(!purchaseCard.cardNumber.equals(purchaseCard.confirmCardNumber)) {
            throw new ValidationException("Card Numbers do not match; ");
        }
    }
}
