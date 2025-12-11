package logicole.servers.asset;

import logicole.apis.asset.ICustodianMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.ECustodianType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.CustodianManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class CustodianMicroservice extends Microservice implements ICustodianMicroserviceApi {

    @Inject
    private CustodianManager custodianManager;

    public CustodianMicroservice() {
        super("Custodian");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = custodianManager;
    }

    @Override
    public Custodian getCustodianRecordById(String id) {
        return custodianManager.getCustodianRecordById(id);
    }

    @Override
    public List<Custodian> getCustodiansBySiteId(String siteId) {
        return this.custodianManager.getCustodiansBySiteId(siteId);
    }

    @Override
    public Custodian createCustodian(Custodian custodian) {
        return custodianManager.createCustodian(custodian);
    }

    @Override
    public Custodian getCustodianByOrgAndCustomer(String customerId, String currentNodeRefId, ECustodianType custodianType) {
        return custodianManager.getCustodianByOrgAndCustomer(customerId, currentNodeRefId, custodianType);
    }

    @Override
    public Custodian saveCustodianInformation(Custodian custodian) {
        return this.custodianManager.saveCustodianInformation(custodian);
    }

    @Override
    public Custodian saveInventoryInformation(String id, Date nextInventoryDate) {
        return this.custodianManager.saveInventoryInformation(id, nextInventoryDate);
    }

    @Override
    public Custodian removeCustodianNote(String id, Note note) {
        return custodianManager.removeCustodianNote(id, note);
    }

    @Override
    public Custodian saveCustodianNote(String id, Note note) {
        return custodianManager.saveCustodianNote(id, note);
    }

    @Override
    public int updateUserProfileRefs(UserProfileRef userProfileRef) {
        return custodianManager.updateUserProfileRefs(userProfileRef);
    }

    @Override
    public int updateManagedByNodeRefs(OrganizationRef organizationRef) {
        return custodianManager.updateManagedByNodeRefs(organizationRef);
    }

    @Override
    public int updateCustomerRefs(OrganizationRef organizationRef) {
        return custodianManager.updateCustomerRefs(organizationRef);
    }

    @Override
    public boolean removeCustodian(String id) {
        return custodianManager.removeCustodian(id);
    }

    @Override
    public boolean removeSubcustodian(String id) {
        return custodianManager.removeSubcustodian(id);
    }

    @Override
    public Custodian saveSubcustodian(Custodian subcustodian) {
        return custodianManager.saveSubcustodian(subcustodian);
    }

    @Override
    public boolean checkIfSubcustodianAssignedToCustomer(String id) {
        return custodianManager.checkIfSubcustodianAssignedToCustomer(id);
    }

    @Override
    public boolean removeAllSubcustodiansAtCustomer(String id) {
        return custodianManager.removeAllSubcustodiansAtCustomer(id);
    }

    @Override
    public List<Custodian> getSubCustodiansByCustomerId(String customerId) {
        return custodianManager.getSubCustodiansByCustomerId(customerId);
    }

    @Override
    public List<Asset> getAssignedEquipmentForSubcustodian(String subcustodianId) {
        return custodianManager.getAssignedEquipmentForSubcustodian(subcustodianId);
    }

    @Override
    public List<Asset> getAssignableEquipmentByCustomerId(String customerId) {
        return custodianManager.getAssignableEquipmentByCustomerId(customerId);
    }

    @Override
    public List<Asset> saveAssignedEquipmentForSubcustodian(List<String> ids, String subcustodianId) {
        return custodianManager.saveAssignedEquipmentForSubcustodian(ids, subcustodianId);
    }

}
