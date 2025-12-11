package logicole.gateway.services.finance.validator;

import logicole.common.datamodels.finance.purchasecard.EPurchaseCardType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.purchasecard.EPurchaseCardSubType;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.user.UserService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PurchaseCardValidator {
    private static final String ERROR_MESSAGE = "Failed to create! ";

    @Inject
    UserService userService;

    public void validatePurchaseCard(PurchaseCard purchaseCard) {
        StringBuilder errMsg = new StringBuilder(ERROR_MESSAGE);

        boolean isValid = true;
        if (StringUtil.isEmptyOrNull(purchaseCard.name)) {
            errMsg.append("Purchase Card Name is required; ");
            isValid = false;
        }

        if (null == purchaseCard.expirationDate) {
            errMsg.append("Expiration Date is required; ");
            isValid = false;
        }

        if (null == purchaseCard.monthlyLimit) {
            errMsg.append("Monthly Limit is required; ");
            isValid = false;
        }

        if (null == purchaseCard.orderLimit) {
            errMsg.append("Order Limit is required; ");
            isValid = false;
        }

        if (StringUtil.isEmptyOrNull(purchaseCard.bankName)) {
            errMsg.append("Bank Name is required; ");
            isValid = false;
        }

        if (null == purchaseCard.availableBalance) {
            errMsg.append("Available Balance is required; ");
            isValid = false;
        }

        if (null == purchaseCard.type) {
            errMsg.append("Card Type is required; ");
            isValid = false;
        }

        if (null == purchaseCard.subType) {
            errMsg.append("Card Sub Type is required; ");
            isValid = false;
        }

        if (purchaseCard.type == EPurchaseCardType.PURCHASE_REQUEST_CARD && purchaseCard.fundingSourceRef != null) {
            errMsg.append("Funding Source must not be provided for Purchase Request; ");
            isValid = false;
        }

        if (purchaseCard.type != EPurchaseCardType.PURCHASE_REQUEST_CARD) {
            if (null == purchaseCard.fundingSourceRef.subType) {
                errMsg.append("Funding Source Sub Type is required; ");
                isValid = false;
            }

            if (null == purchaseCard.fundingSourceRef && StringUtil.isEmptyOrNull(purchaseCard.fundingSourceRef.id)) {
                errMsg.append("Funding Source is required; ");
                isValid = false;
            }
        }

        if (null == purchaseCard.managedByOrganizationRef && StringUtil.isEmptyOrNull(purchaseCard.managedByOrganizationRef.id)) {
            errMsg.append("Managed By Organization is required; ");
            isValid = false;
        }

        boolean cardholderOK = true;
        if (purchaseCard.userProfileRef == null && StringUtil.isEmptyOrNull(purchaseCard.userProfileRef.id)) {
            errMsg.append("Cardholder is required; ");
            isValid = false;
            cardholderOK = false;
        }

        boolean approvingOfficailOK = true;
        if (purchaseCard.approvingOfficial == null && StringUtil.isEmptyOrNull(purchaseCard.approvingOfficial.id)) {
            errMsg.append("Approving Official is required; ");
            isValid = false;
            approvingOfficailOK = false;
        }

        if (cardholderOK && approvingOfficailOK) {
            UserProfile cardholder = userService.getUserProfileById(purchaseCard.userProfileRef.getId());
            UserProfile approvingOfficial = userService.getUserProfileById(purchaseCard.approvingOfficial.getId());
            if (cardholder.pkiDn.equals(approvingOfficial.pkiDn)) {
                errMsg.append("Cardholder not allowed to be Approving Official");
                isValid = false;
            }
        }

        // Rules
        if (!checkPurchaseCardRules(purchaseCard)) {
            errMsg.append(String.format("Invalid Card Type: %s, Card Sub Type: %s and Card Funding Source Type: %s selected; ",
                    purchaseCard.type, purchaseCard.subType, purchaseCard.fundingSourceRef.subType));
            throw new ApplicationException(errMsg.toString());
        }

        if (!isValid) {
            throw new ApplicationException(errMsg.toString());
        }
    }

    private boolean checkPurchaseCardRules(PurchaseCard purchaseCard) {
        boolean isValid = false;
        if (purchaseCard.type == EPurchaseCardType.PURCHASE_REQUEST_CARD) {
            isValid = true;
        }
        if (purchaseCard.type == EPurchaseCardType.PURCHASE_CARD) {
            if (purchaseCard.subType == EPurchaseCardSubType.BULK) {
                if (purchaseCard.fundingSourceType == EFundingSourceSubType.LOG) {
                    isValid = true;
                } else if(purchaseCard.fundingSourceType == EFundingSourceSubType.CUSTOMER) {
                    isValid = true;
                } else if(purchaseCard.fundingSourceType == EFundingSourceSubType.SUPPLEMENTAL) {
                    isValid = true;
                }
            } else if (purchaseCard.subType == EPurchaseCardSubType.OBLIGATIONAL) {
                if (purchaseCard.fundingSourceType == EFundingSourceSubType.LOG) {
                    isValid = true;
                } else if(purchaseCard.fundingSourceType == EFundingSourceSubType.CUSTOMER) {
                    isValid = true;
                }
            }
        }
        return isValid;
    }

    public void validatePurchaseCardRegister(PurchaseCardRegister purchaseCardRegister) {
        StringBuilder errMsg = new StringBuilder(ERROR_MESSAGE);
        boolean isValid = true;
        if (null == purchaseCardRegister.orderTypeCode) {
            errMsg.append("Order Type Code is required");
            isValid = false;
        }

        if (null == purchaseCardRegister.purchaseCardRef && StringUtil.isEmptyOrNull(purchaseCardRegister.purchaseCardRef.id)) {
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

        if (!isValid) {
            throw new ApplicationException(errMsg.toString());
        }
    }
}
