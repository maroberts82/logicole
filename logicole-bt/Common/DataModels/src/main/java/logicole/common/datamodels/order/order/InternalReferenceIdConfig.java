package logicole.common.datamodels.order.order;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

import java.security.PublicKey;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalReferenceIdConfig extends PersistedEntity {

    public String description;
    public OrganizationRef nodeRef;
    public String type;
    public Integer start;
    public Integer end;
    public Integer last;
    public String  updatedBy;
    public Date updateDate;



}
