package logicole.common.datamodels.finance.output;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Obligations implements IReferencedData {

    public final String id = UUID.randomUUID().toString();;
    public final Date createdDate = new Date();
    public FinancialSystemRef financialSystemRef;
    public OrganizationRef managedByNodeRef;
    public String includedBuyerIds;
    public String milServiceId;
    public String supplementalAddress;
    public Date fiscalYear;
    public String batchIdentifier;
    public MonetaryValue batchTotal = new MonetaryValue();
    public List<Obligation> obligations = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public ObligationsRef getRef() {
        ObligationsRef ref = new ObligationsRef();
        ref.id = id;
        ref.createdDate = createdDate;
        ref.obligationRefs = new ArrayList<>();
        for (Obligation ob: obligations) {
            ref.obligationRefs.add(ob.getRef());
        }
        return ref;
    }

}
