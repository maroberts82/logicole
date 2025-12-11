package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.DurableItemsOnLoan;
import logicole.common.datamodels.asset.management.DurableItemsOnLoanRef;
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
public class DurableItemsOnLoanDao extends BaseAssetDao<DurableItemsOnLoan> {
    @Inject
    DateUtil dateUtil;

    private static final String COLLECTION_NAME = "DurableItemsOnLoan";
    private static final boolean ALLOW_DELETE = true;
    private static final String EQUIPMENT_LOAN_REF = "equipmentLoanRef";
    private static final String EQUIPMENT_LOAN_REF_ID = EQUIPMENT_LOAN_REF + ".id";
    private static final String ID_FIELD = "_id";
    private static final String LOAN_END_DATE = "loanEndDate";

    public DurableItemsOnLoanDao() { super(DurableItemsOnLoan.class, COLLECTION_NAME, DurableItemsOnLoanRef.class, ALLOW_DELETE); }

    public List<DurableItemsOnLoan> getDurableItemsByLoanId(String loanId) {
        Query<DurableItemsOnLoan> query = getQuery();
        query.field(EQUIPMENT_LOAN_REF_ID).equal(loanId);

       return query.asList();
    }

    public Date getDurableItemRenewalDateById(String durableItemId) {
        DurableItemsOnLoan durableItemsOnLoan;
        Query<DurableItemsOnLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(durableItemId));

        durableItemsOnLoan = query.get();

        return durableItemsOnLoan.loanEndDate;
    }

    public void renewDurableItemsOnLoan(String durableItemId, Integer additionalRenewalDays, Date currentRenewalDate) {
        Date newLoanEndDate = dateUtil.manipulateDate(currentRenewalDate, Calendar.DATE, additionalRenewalDays);
        Query<DurableItemsOnLoan> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(durableItemId));

        UpdateOperations<DurableItemsOnLoan> op = getDatabaseOperation();
        op.set(LOAN_END_DATE, newLoanEndDate);

        findOneAndUpdate(query, op);
    }
}
