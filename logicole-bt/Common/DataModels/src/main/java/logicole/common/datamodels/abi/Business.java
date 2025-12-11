package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Business extends PersistedEntity implements IReferencedData {

    public String businessName;
    public Boolean isActive;
    public Boolean isEconomicallyDisadvantagedWomanOwnedSmallBusiness;
    public Boolean isHubzoneSmallBusiness;
    public Boolean isManufacturer;
    public Boolean isServiceDisabledVeteranOwnedSmallBusiness;
    public Boolean isSmallBusiness;
    public Boolean isSmallDisadvantagedBusiness;
    public Boolean isVerified = false;
    public Boolean isVeteranOwnedSmallBusiness;
    public Boolean isWomanOwnedSmallBusiness;
    public String prefix = "NONE";
    public List<String> associatedBusinessNames;

    public Business() {}

    public Business(String businessName) {
        this.businessName = businessName;
        String prefix4 = businessName.replaceAll("[^a-zA-Z]", "").toUpperCase(); // letters only
        if (prefix4.length() == 0) {
            prefix4 = "NONE";
        }
        if (prefix4.length() > 4) {
            prefix4 = prefix4.substring(0, 4);
        }
        this.prefix = prefix4;
        this.isActive = true;
        this.isEconomicallyDisadvantagedWomanOwnedSmallBusiness = false;
        this.isHubzoneSmallBusiness = false;
        this.isManufacturer = true;
        this.isServiceDisabledVeteranOwnedSmallBusiness = false;
        this.isSmallBusiness = false;
        this.isSmallDisadvantagedBusiness = false;
        this.isVerified = false;
        this.isVeteranOwnedSmallBusiness = false;
        this.isWomanOwnedSmallBusiness = false;
        if (this.associatedBusinessNames == null){
            this.associatedBusinessNames = new ArrayList<>();
        }
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public BusinessRef getRef() {
        return new BusinessRef(getId(),
                businessName,
                prefix);
    }
}
