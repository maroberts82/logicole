package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class SellerType extends PersistedEntity implements IReferencedData {
    public String id;
    public String sellerType;
    public String sellerTypeDescription;
    public boolean isExternal;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SellerTypeRef getRef() {
        SellerTypeRef ref = new SellerTypeRef();
        ref.id = id;
        ref.sellerTypeDescription = sellerTypeDescription;
        ref.sellerType = sellerType;
        ref.isExternal = isExternal;
        return ref;
    }
}
