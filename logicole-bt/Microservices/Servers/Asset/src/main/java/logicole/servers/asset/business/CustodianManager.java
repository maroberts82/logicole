package logicole.servers.asset.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.ECustodianType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.asset.dao.CustodianDao;
import logicole.servers.asset.dao.MedicalEquipmentDao;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class CustodianManager extends BaseAssetManager {

    @Inject
    private CustodianDao custodianDao;
    @Inject
    private MedicalEquipmentDao medicalEquipmentDao;

    public Custodian getCustodianRecordById(String id) {
        return custodianDao.findById(id);
    }

    public List<Custodian> getCustodiansBySiteId(String siteId) {
        return this.custodianDao.getCustodiansBySiteId(siteId);
    }

    public Custodian createCustodian(Custodian custodian) {
        Custodian persistedCustodian = custodianDao.save(custodian);
        if (persistedCustodian.custodianType.equals(ECustodianType.CUSTODIAN)) {
            medicalEquipmentDao.setCustodianForMedicalEquipmentByCustomerId(persistedCustodian.customerRef.getId(), persistedCustodian.getRef());
        }
        return persistedCustodian;
    }

    public Custodian getCustodianByOrgAndCustomer(String customerId, String currentNodeRefId, ECustodianType custodianType) {
        return custodianDao.getCustodianByOrgAndCustomer(customerId, currentNodeRefId, custodianType);
    }

    public Custodian saveCustodianInformation(Custodian custodian) {
        Custodian currentCustodian = getCustodianRecordById(custodian.getId());
        if (currentCustodian != null && !currentCustodian.profileRef.getId().equals(custodian.profileRef.getId())) {
            Note note = createChangeCustodianNote(currentCustodian.profileRef.fullName, custodian.profileRef.fullName);
            custodian.notes.add(note);
        }
        return custodianDao.update(custodian);
    }

    public Custodian saveInventoryInformation(String id, Date nextInventoryDate) {
        Custodian custodian = getCustodianRecordById(id);
        custodian.nextInventoryDate = nextInventoryDate;
        return custodianDao.update(custodian);
    }

    public Custodian removeCustodianNote(String id, Note note) {
        return custodianDao.removeCustodianNote(id, note);
    }

    public Custodian saveCustodianNote(String id, Note note) {
        return custodianDao.saveCustodianNote(id, note);
    }

    public int updateUserProfileRefs(UserProfileRef userProfileRef) {
        return custodianDao.updateUserProfileRefs(userProfileRef);
    }

    public int updateManagedByNodeRefs(OrganizationRef organizationRef) {
        return custodianDao.updateManagedByNodeRefs(organizationRef);
    }

    public int updateCustomerRefs(OrganizationRef organizationRef) {
        return custodianDao.updateCustomerRefs(organizationRef);
    }

    public boolean removeCustodian(String id) {
        Custodian custodian = custodianDao.findById(id);
        List<Custodian> subCustodians = custodianDao.getSubCustodiansByCustomerId(custodian.customerRef.getId());
        if (!subCustodians.isEmpty()) {
            throw new ApplicationException("Cannot remove custodian. This custodian has sub custodian(s).");
        }
        List<Asset> customerEquipment = medicalEquipmentDao.getMedicalEquipmentByCustomerId(custodian.customerRef.getId());
        if (!customerEquipment.isEmpty()) {
            throw new ApplicationException("Cannot remove custodian. This custodian has Medical Equipment on file");
        }
        custodianDao.deleteById(id);
        return true;
    }

    public boolean removeSubcustodian(String id) {
        Custodian custodian = custodianDao.findById(id);
        if (medicalEquipmentDao.subCustodianHasEquipmentAssigned(id, custodian.customerRef.id)) {
            throw new ApplicationException("Subcustodian cannot be deleted. This subcustodian has Medical Equipment on file");
        }
        custodianDao.deleteById(id);
        return true;
    }

    public Custodian saveSubcustodian(Custodian subcustodian) {
        return custodianDao.update(subcustodian);
    }

    public boolean checkIfSubcustodianAssignedToCustomer(String id) {
        Custodian custodian = custodianDao.findById(id);
        List<Custodian> subCustodians = custodianDao.getSubCustodiansByCustomerId(custodian.customerRef.getId());
        return !subCustodians.isEmpty();
    }

    public boolean removeAllSubcustodiansAtCustomer(String id) {
        Custodian custodian = custodianDao.findById(id);
        List<Custodian> subCustodians = custodianDao.getSubCustodiansByCustomerId(custodian.customerRef.getId());

        List<String> subCustodianIds = subCustodians.stream()
                .map(PersistedEntity::getId)
                .collect(Collectors.toList());

        List<ObjectId> objectIds = new ArrayList<>();
        for (String subCustodianId : subCustodianIds) {
            objectIds.add(new ObjectId(subCustodianId));
        }

        custodianDao.deleteByIds(objectIds);
        return true;
    }

    private Note createChangeCustodianNote(String previousCustodian, String currentCustodian) {
        Note note = new Note();
        note.noteId = UUID.randomUUID().toString();
        note.dateCreated = new Date();
        String userName = getCurrentUser().fullName;
        String[] parts = userName.split(",");
        note.firstName = (parts.length > 1) ? parts[1].trim() : null;
        note.lastName = (parts.length > 0) ? parts[0].trim() : null;
        note.noteText = String.format("Custodian was changed from %s to %s", previousCustodian, currentCustodian);
        return note;
    }

    public List<Custodian> getSubCustodiansByCustomerId(String customerId) {
        return custodianDao.getSubCustodiansByCustomerId(customerId);
    }

    public List<Asset> getAssignedEquipmentForSubcustodian(String subcustodianId) {
        return medicalEquipmentDao.getAssignedEquipmentForSubCustodian(subcustodianId);
    }

    public List<Asset> getAssignableEquipmentByCustomerId(String customerId) {
        return medicalEquipmentDao.getAssignableEquipmentByCustomerId(customerId);
    }

    public List<Asset> saveAssignedEquipmentForSubcustodian(List<String> ids, String subcustodianId) {
        Custodian subCustodian = custodianDao.findById(subcustodianId);
        if (subCustodian == null || !ECustodianType.SUBCUSTODIAN.equals(subCustodian.custodianType)) {
            throw new ApplicationException("Invalid Subcustodian");
        }
        medicalEquipmentDao.unassignedEquipmentForSubCustodian(subCustodian.getId());
        if (!ids.isEmpty()) {
            medicalEquipmentDao.assignEquipmentForSubCustodian(ids, subCustodian.customerRef.getId(), subCustodian.getRef());
        }
        return medicalEquipmentDao.getAssignedEquipmentForSubCustodian(subcustodianId);
    }
}
