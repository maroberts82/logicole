package logicole.common.datamodels.receipt;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReceiptDetail extends PersistedEntity implements IReferencedData {
    public DueinRef dueinRef = new DueinRef();
    public List<Discrepancy> discrepancies;
    public List<Attachment> attachments = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();
    public List<DueOut> dueouts = new ArrayList<>();

    @Override
    @JsonIgnore
    @BsonIgnore
    public ReceiptRef getRef() {
        ReceiptRef ref = new ReceiptRef();
        ref.id = getId();
        ref.name = dueinRef.documentNumber;
        return ref;
    }

}
