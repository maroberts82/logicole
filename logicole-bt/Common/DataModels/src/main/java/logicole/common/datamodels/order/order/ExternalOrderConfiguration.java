package logicole.common.datamodels.order.order;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalOrderConfiguration extends PersistedEntity {

    public String organizationLabel;
    public String DUNSCode;
    public String DUNSTypeId;
    public List<ExternalVendor> externalVendors = new ArrayList<>();
}
