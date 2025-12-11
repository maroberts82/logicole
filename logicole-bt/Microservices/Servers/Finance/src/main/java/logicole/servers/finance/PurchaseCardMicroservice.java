package logicole.servers.finance;

import logicole.apis.finance.IPurchaseCardMicroserviceApi;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.finance.purchasecard.PurchaseCardRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.PurchaseCardManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class PurchaseCardMicroservice extends Microservice implements IPurchaseCardMicroserviceApi {

    @Inject
    private PurchaseCardManager purchaseCardManager;

    public PurchaseCardMicroservice() {
        super("Purchase Card Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = purchaseCardManager;
    }

    @Override
    public PurchaseCard createPurchaseCard(PurchaseCard purchaseCard) {
        return purchaseCardManager.createPurchaseCard(purchaseCard);
    }

    @Override
    public PurchaseCard updatePurchaseCard(PurchaseCard purchaseCard) {
        return purchaseCardManager.updatePurchaseCard(purchaseCard);
    }

    @Override
    public PurchaseCard getPurchaseCardById(String id) {
        return purchaseCardManager.getPurchaseCardById(id);
    }

    @Override
    public List<PurchaseCard> getPurchaseCardsByRef(UserProfileRef userProfileRef) {
        return purchaseCardManager.getPurchaseCardsByRef(userProfileRef);
    }

    @Override
    public List<PurchaseCard> getPurchaseCardsBySearchText(String searchText, String userProfileId) {
        return purchaseCardManager.getPurchaseCardsBySearchText(searchText, userProfileId);
    }

    @Override
    public List<PurchaseCardRef> getActivePurchaseCardsByFundingNode(String fundingNodeId) {
        return purchaseCardManager.getActivePurchaseCardsByFundingNode(fundingNodeId);
    }

    @Override
    public List<PurchaseCard> getPurchaseCardsByOrg(OrganizationRef organizationRef) {
        return purchaseCardManager.getPurchaseCardsByOrg(organizationRef);
    }

    @Override
    public void delete(String id) {
        purchaseCardManager.delete(id);
    }

    @Override
    public String getConfigurationValue(String configurationName) {
        Configuration configuration = purchaseCardManager.getConfigurationValue(configurationName);
        if (configuration == null) {
            throw new ApplicationException("Configuration value not found for " + configurationName);
        }
        return configuration.value;
    }

    @Override
    public boolean verifyApprovingOfficialHasValidCardCount(List<String> approvingOfficialProfileIds, String purchaseCardId) {
        return purchaseCardManager.verifyApprovingOfficialHasValidCardCount(approvingOfficialProfileIds, purchaseCardId);
    }

    @Override
    public List<PurchaseCard> getActiveCardsForApprovingOfficial( String profileId) {
        return purchaseCardManager.getActiveCardsForApprovingOfficial(profileId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        purchaseCardManager.processDataReferenceUpdate(dataReferenceUpdate);
    }
}
