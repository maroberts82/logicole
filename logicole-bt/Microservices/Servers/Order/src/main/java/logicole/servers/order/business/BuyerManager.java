package logicole.servers.order.business;


import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.order.dao.BuyerDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class BuyerManager extends BaseManager {
    public static final String CUSTOMER_NOT_FOUND_EXCEPTION = "No Customer is associated to this profile";

    @Inject
    private BuyerDao buyerDao;

    public List<Buyer> getMyBuyerList() {
        CurrentUserBtRef currentUserBT = getCurrentUser();
        return buyerDao.getBuyersForOrganizationId(currentUserBT.currentOrgId);
    }

    public Buyer getBuyerById(String buyerId){
        return buyerDao.findById(buyerId);
    }

    public Buyer saveBuyer(Buyer buyer) {

        return buyerDao.save(buyer);
    }

    public Buyer deleteBuyer(String buyerId) {
        Buyer buyerToDelete = buyerDao.findById(buyerId);

        buyerDao.delete(buyerToDelete);
        return buyerToDelete;
    }

    public List<Buyer> getBuyersForOrganizationId(String organizationId) {
        return buyerDao.getBuyersForOrganizationId(organizationId);
    }

    public List<Buyer> getBuyersForOrganizationIds(List<String> nodeIds) {
        return buyerDao.getBuyersForOrganizationIds(nodeIds);
    }

    public List<Buyer> getBuyersForManagedByNodeIdentifier(String nodeIdentifier) {
        return buyerDao.getBuyersForManagedByNodeIdentifier(nodeIdentifier);
    }

    public Buyer getBuyerForNodeId(String nodeId) {
        return buyerDao.getBuyerForNodeId(nodeId);
    }

    public Buyer saveBuyersShippingAddress(Address address){
        CurrentUserBtRef currentUserBT = getCurrentUser();
        Buyer buyer = getBuyerForNodeId(currentUserBT.currentOrgId);
        if(Objects.isNull(buyer)){
            throw new ApplicationException(CUSTOMER_NOT_FOUND_EXCEPTION);
        }
        List<Address> addresses = new ArrayList<>();
        addresses.add(address);
        buyer.Address = addresses;
        buyer = buyerDao.save(buyer);
        return buyer;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                buyerDao.updateOrganizationRef(organizationRef);
                break;
            default:
                break;
        }
    }
}

