package logicole.common.datamodels.slep;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

import logicole.common.datamodels.PersistedEntity;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepUserProfile extends PersistedEntity {

	public String customer;
	public String comment;
	public String updatedBy;
	public Date updatedDate;
	public Boolean isActive;
	
	@JsonUnwrapped
	public AppUserProfileRef appUserProfileRef;
	@JsonProperty("dodaacs")
	public List<SlepDodaacRef> slepDodaacRefs;
}
