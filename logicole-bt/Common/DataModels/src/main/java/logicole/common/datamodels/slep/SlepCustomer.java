package logicole.common.datamodels.slep;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.PersistedEntity;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepCustomer extends PersistedEntity {

    public String customerId;
    public Boolean isDod;
    
    public Date updatedDate;
    public String updatedBy;
}
