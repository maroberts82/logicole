package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Consumer {
    public EConsumerScope scope;
    public OrganizationRef pointerNodeRef;
    public ProviderRef providerRef;



}
