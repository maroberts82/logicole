package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;


@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeAssemblageProduct extends PersistedEntity implements IReferencedData {

    public Integer externalReferenceNumber;
    public String productIdentifier;
    public Integer allowanceQuantity;
    public String associatedSupportItemsOfEquipmentType;
    public String medicalUnitAssemblageGroupCode;
    public CriticalRef criticalRef;
    public Integer criticalQuantity;
    public AuthoritativeAssemblageRef authoritativeAssemblageRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AuthoritativeAssemblageProductRef getRef() {
        return new AuthoritativeAssemblageProductRef(getId(),
                externalReferenceNumber, productIdentifier, allowanceQuantity);
    }
}
