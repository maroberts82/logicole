package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.datamodels.PersistedEntity;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PickList extends PersistedEntity {
    public String name;
    public String assignedUser;
    public String sellerId;
    public String inventorySystemId;
    public EPickListStatus status;
    public String dateString;
    public int sequence;
    @LcJsonFormatDate
    public Date updateDate;
    public String updatedBy;
    public List<PickDetails> pickDetails;
    public List<Note> notes = new ArrayList<>();
    public BuyerRef buyerRef;

    @BsonIgnore
    public String sellerName;

    @BsonIgnore
    public Address shippingAddress;
}

