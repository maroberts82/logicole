package logicole.gateway.services.finance.workflow.validator;

import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.common.general.util.string.StringUtil;
import logicole.common.general.exception.VerificationException;
import logicole.gateway.services.finance.PurchaseCardService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
@Named("PurchaseCardVerificationValidator")
public class PurchaseCardVerificationValidator implements IWorkflowValidator<PurchaseCard> {
    @Inject
    PurchaseCardService purchaseCardService;

    @Override
    public void validate(WorkflowState workflowState, PurchaseCard purchaseCard) {
        PurchaseCard validatedPurchaseCard = purchaseCardService.getPurchaseCardById(purchaseCard.getId(), false);
        if(StringUtil.isBlankOrNull(purchaseCard.cardNumber)) {
            throw new VerificationException("CardNumber is required; ");
        }

        if(StringUtil.isBlankOrNull(purchaseCard.confirmCardNumber)) {
            throw new VerificationException("ConfirmCardNumber is required; ");
        }

        if(!purchaseCard.cardNumber.equals(purchaseCard.confirmCardNumber)) {
            throw new VerificationException("Card Numbers do not match; ");
        }

        if (!purchaseCardService.verifyApprovingOfficialHasValidCardCount(purchaseCard)) {
            throw new VerificationException("Approving Official cannot be designated to more than 7 Active cards; ");
        }

        // Make sure the Validated PurchaseCard (Ao/APC) equals with the Card Holder
        if(!validatedPurchaseCard.cardNumber.equals(purchaseCard.cardNumber) &&
                !validatedPurchaseCard.confirmCardNumber.equals(purchaseCard.confirmCardNumber)) {
            ++validatedPurchaseCard.cardVerificationAttempts;
            purchaseCardService.updatePurchaseCard(validatedPurchaseCard);
            throw new VerificationException("The purchase card number you have entered does not match and cannot be validated. You have three tries to correctly match the purchase card entry; ");
        }
    }
}
