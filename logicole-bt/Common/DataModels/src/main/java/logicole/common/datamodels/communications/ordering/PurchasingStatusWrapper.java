package logicole.common.datamodels.communications.ordering;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.pricelookup.PriceLookupResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchasingStatusWrapper {
    public ERequestType statusType;
    public ERequestSubtype statusSubtype;
    public List<PurchasingStatusDTO> statusList;
    public Boolean translationSuccessful;
    public List<String> translationErrors;
    public Boolean isWideAreaWorkflow;

    // This is added for future use when Price Lookup is implemented.
    public List<PriceLookupResponse> priceLookupResponse;

    public PurchasingStatusWrapper() {
        statusList = new ArrayList<>();
        translationErrors = new ArrayList<>();
        isWideAreaWorkflow = false;
    }
}
