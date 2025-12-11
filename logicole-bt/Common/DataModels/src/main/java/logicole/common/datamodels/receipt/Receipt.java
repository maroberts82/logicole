package logicole.common.datamodels.receipt;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Receipt extends PersistedEntity implements IReferencedData {
    public String contractNumber;
    public CurrentUserBtRef userRef = new CurrentUserBtRef();
    @LcJsonFormatDate
    public Date createdDate;
    public MonetaryValue price;
    public DueIn dueIn = new DueIn();
    public Integer cancelledQuantity;
    public Boolean completed;
    public String receiptStatus;
    public List<ManifestDetail> manifestItems;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ReceiptRef getRef() {
        ReceiptRef ref = new ReceiptRef();
        ref.id = getId();
        ref.name = dueIn.documentNumber;
        return ref;
    }

    @JsonIgnore
    @BsonIgnore
    public int getManifestDetailSumQuantity() {
        int quantity = 0;
        if (!Objects.isNull(manifestItems)) {
            for (ManifestDetail item : this.manifestItems) {
                quantity += item.quantity;
            }
        }
        return quantity;
    }

}
