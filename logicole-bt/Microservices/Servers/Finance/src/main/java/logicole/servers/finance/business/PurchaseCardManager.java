package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.purchasecard.EPurchaseCardType;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRegister;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.PurchaseCardDao;
import logicole.servers.finance.dao.PurchaseCardRegisterDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class PurchaseCardManager extends BaseManager {
    public static final String ERROR_MESSAGE = "Failed to create! ";
    private static final int APPROVING_OFFICIAL_PURCHASE_CARD_CAP = 7;

    @Inject
    private PurchaseCardDao purchaseCardDao;
    @Inject
    private PurchaseCardRegisterDao purchaseCardRegisterDao;
    @Inject
    private FundingNodeDao fundingNodeDao;
    @Inject
    private StringUtil stringUtil;

    @PostConstruct
    public void postConstruct() {
        setDatabaseProperties("finance");
        this.baseMongoDao = purchaseCardDao;
    }

    public PurchaseCard createPurchaseCard(PurchaseCard purchaseCard) {
        // Add alias
        purchaseCard.alias = stringUtil.getUniqueIdentifier();
        return purchaseCardDao.insert(purchaseCard);
    }

    public PurchaseCard updatePurchaseCard(PurchaseCard purchaseCard) {
        StringBuilder errMsg = new StringBuilder(ERROR_MESSAGE);

        // Validate required fields
        if (!validateRequiredFieldsForPC(purchaseCard, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }

        return purchaseCardDao.update(purchaseCard);
    }

    private boolean validateRequiredFieldsForPC(PurchaseCard purchaseCard, StringBuilder errMsg) {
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

        MonetaryValue monthlyLimit = purchaseCard.monthlyLimit;
        MonetaryValue orderLimit = purchaseCard.orderLimit;
        var zero = new MonetaryValue(0);
        if (monthlyLimit == null || orderLimit == null
                || monthlyLimit.compareTo(zero) <= 0
                || orderLimit.compareTo(zero) <= 0) {
            errMsg.append("Monthly limit and order limit are required ");
            isValid = false;
        } else {
            if (monthlyLimit.compareTo(orderLimit) < 0 ) {
                errMsg.append("Order Limit exceeds Monthly Limit; ");
                isValid = false;
            }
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

        if (purchaseCard.type != EPurchaseCardType.PURCHASE_REQUEST_CARD) {
            if (null == purchaseCard.fundingSourceType) {
                errMsg.append("Funding Source Type is required; ");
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
        return isValid;
    }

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

        return isValid;
    }

    public PurchaseCard getPurchaseCardById(String id) {
        return purchaseCardDao.findById(id);
    }

    public List<PurchaseCard> getPurchaseCardsByRef(UserProfileRef userProfileRef) {
        return purchaseCardDao.getPurchaseCardsByRef(userProfileRef);
    }

   public List<PurchaseCard> getPurchaseCardsBySearchText(String searchText, String userProfileId) {
       return purchaseCardDao.getPurchaseCardsBySearchText(searchText, userProfileId);
   }

    public List<PurchaseCardRef> getActivePurchaseCardsByFundingNode(String fundingNodeId) {
        FundingNode fundingNode = fundingNodeDao.getFundingNodeById(fundingNodeId);
        if (fundingNode.fundingSourceRefs == null) {
            throw new ApplicationException("Funding Node does not have a funding source");
        }
        Date now = new Date();
        if (fundingNode.expiredDate != null && now.after(fundingNode.expiredDate)) {
            throw new ApplicationException("The selected fund is expired");
        }
        List<PurchaseCard> cards = purchaseCardDao.getActivePurchaseCardsByFundingNode(fundingNode.fundingSourceRefs.get(0).id, getCurrentUser().id);
        List<PurchaseCardRef> cardRefs = new ArrayList<>();
        cards.forEach(card -> {
            cardRefs.add(card.getRef());
        });
        return cardRefs;
    }

   public List<PurchaseCard> getPurchaseCardsByOrg(OrganizationRef organizationRef) {
      return purchaseCardDao.getPurchaseCardsByOrg(organizationRef);
   }

    public PurchaseCard findById(String purchaseCardId) {
        return purchaseCardDao.findById(purchaseCardId);
    }

    public void delete(String id) {
        purchaseCardDao.deleteById(id);
    }

    public Configuration getConfigurationValue(String configurationName) {
        return configurationDao.getConfigurationByName(configurationName);
    }

    public boolean verifyApprovingOfficialHasValidCardCount(List<String> approvingOfficialProfileIds, String purchaseCardId) {
        return (purchaseCardDao.getApprovingOfficialCardCount(approvingOfficialProfileIds, purchaseCardId) < APPROVING_OFFICIAL_PURCHASE_CARD_CAP);
    }

    public List<PurchaseCard> getActiveCardsForApprovingOfficial(String profileId) {
        return purchaseCardDao.getActiveCardsForApprovingOfficial(profileId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                processOrganizationRefUpdate(dataReferenceUpdate);
                break;
            default:
                logger.warn(String.format("Invalid DataReferenceUpdate object type specified (%s) for PurchaseCardManager.", dataReferenceUpdate.getRefObjectName()));
                break;
        }
    }

    private void processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an OrganizationRef.");
        }
        OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
        int recordsUpdated = 0;
        recordsUpdated = recordsUpdated + purchaseCardDao.updateOrganizationRef(organizationRef);

        logger.info("Updated {} OrganizationRef references to organization id {} in PurchaseCard documents.", recordsUpdated, organizationRef.getId());
    }
}
