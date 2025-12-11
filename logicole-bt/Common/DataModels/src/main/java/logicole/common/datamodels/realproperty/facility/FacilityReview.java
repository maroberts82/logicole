package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewTypeRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FacilityReview extends PersistedEntity {
    public FacilityRef facilityRef = new FacilityRef();
    @LcJsonFormatDate
    public Date reviewDate;
    public AssetReviewTypeRef assetReviewTypeRef = new AssetReviewTypeRef();
    public MonetaryValue fairMarketValue;
    public String assetReviewIdentifier;
    public String assetReviewDescription;
    public String dmlssEventSerial;
    @BsonIgnore
    public boolean isMarkedForDelete;
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();
}
