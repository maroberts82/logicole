package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.MedicalEquipmentItemsOnLoan;
import logicole.common.datamodels.asset.management.MedicalEquipmentItemsOnLoanRef;
import logicole.common.general.util.DateUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Dependent
public class MedicalEquipmentItemsOnLoanDao extends BaseAssetDao<MedicalEquipmentItemsOnLoan> {
    @Inject
    DateUtil dateUtil;

    private static final String COLLECTION_NAME = "MedicalEquipmentItemsOnLoan";
    private static final boolean ALLOW_DELETE = true;
    private static final String EQUIPMENT_LOAN_REF = "equipmentLoanRef";
    private static final String EQUIPMENT_LOAN_REF_ID = EQUIPMENT_LOAN_REF + ".id";
    private static final String ID_FIELD = "_id";
    private static final String LOAN_END_DATE = "loanEndDate";

    public MedicalEquipmentItemsOnLoanDao() { super(MedicalEquipmentItemsOnLoan.class, COLLECTION_NAME, MedicalEquipmentItemsOnLoanRef.class, ALLOW_DELETE); }

    public List<MedicalEquipmentItemsOnLoan> getEquipmentItemsByLoanId(String loanId) {
        Query<MedicalEquipmentItemsOnLoan> query = getQuery();
        query.field(EQUIPMENT_LOAN_REF_ID).equal(loanId);

       return query.asList();
    }

    public Date getEquipmentItemRenewalDateById(String equipmentId) {
        MedicalEquipmentItemsOnLoan medicalEquipmentItemsOnLoan;
        Query<MedicalEquipmentItemsOnLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(equipmentId));

        medicalEquipmentItemsOnLoan = query.get();

        return medicalEquipmentItemsOnLoan.loanEndDate;
    }

    public void renewEquipmentItemsOnLoan(String equipmentId, Integer additionalRenewalDays, Date currentRenewalDate) {
        Date newLoanEndDate = dateUtil.manipulateDate(currentRenewalDate, Calendar.DATE, additionalRenewalDays);
        Query<MedicalEquipmentItemsOnLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(equipmentId));

        UpdateOperations<MedicalEquipmentItemsOnLoan> op = getDatabaseOperation();
        op.set(LOAN_END_DATE, newLoanEndDate);

        findOneAndUpdate(query, op);
    }
}
