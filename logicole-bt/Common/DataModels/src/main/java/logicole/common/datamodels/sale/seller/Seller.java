package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Seller extends PersistedEntity implements IReferencedData {

    public Integer estimatedLeadDays;
    public String doDAAC;
    public boolean isExternal;
    public boolean isEconomicallyDisadvantagedWomanOwnedSmallBusiness;
    public boolean isPurchaseCardEligible;
    public String sellerName;
    public SellerTypeRef sellerTypeRef;
    public boolean isSmallBusiness;
    public boolean isWomanOwnedSmallBusiness;
    public boolean isSmallDisadvantagedBusiness;
    public MonetaryValue minimumOrderValue;
    public MonetaryValue maximumOrderValue;
    public String primeVendorCd;
    public String organizationIdentifier;
    public ConnectionParameters connectionParameters;
    public String vendorDunBradstreetSerial;
    public boolean isHubzoneSmallBusiness;
    public boolean isDebarred;
    public String freeOnBoard;
    public boolean isActive;
    public boolean isVeteranOwnedSmallBusiness;
    public boolean isServiceDisabledVeteranOwnedSmallBusiness;
    public String url;
    public String login;
    public String password;
    public String submissionFormType;
    public String printSubmissionFormType;
    public boolean tewlsIndicator;
    public String startingCallNumber;
    public String endingCallNumber;
    public MonetaryValue overShipmentAmount;
    public String vendorIdentification;
    public String discountTerms;
    public String contractNumber;
    public Date contractStartDate;
    public Date contractEndDate;
    public String uniqueEntityIdentifier;
    public boolean isNonReimbursable;
    public String routingIdentifierCode;
    public boolean reviewSubmittedOrders;
    public boolean sendOrdersToDmlss;

    @BsonIgnore
    public SellerTypeOrderConfiguration sellerTypeOrderConfiguration;

    @BsonIgnore
    public List<SellerLocation> locations = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public SellerRef getRef() {
        SellerRef ref = new SellerRef();
        ref.id = getId();
        ref.sellerName = sellerName;
        ref.sellerType = sellerTypeRef.sellerType;
        ref.isExternal = isExternal;
        ref.currentNodeId = organizationIdentifier;
        ref.isPurchaseCardEligible = isPurchaseCardEligible;
        return ref;
    }

}
