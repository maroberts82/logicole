package logicole.common.datamodels.communications.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommunicationResponse extends BaseCommunicationsResponse implements IReferencedData {

    // This property is intended to hold the id value of the object being processed. For example, if we are
    // processing an Order object then the id value will be the order.getId() value.
    public String relatedTransactionId;

    @Override
    @JsonIgnore
    @BsonIgnore
    public CommunicationResponseRef getRef() {
        CommunicationResponseRef ref = new CommunicationResponseRef();
        ref.id = getId();
        ref.name = responseSubtype.displayText;
        ref.transactionId = relatedTransactionId;
        return ref;
    }
}
