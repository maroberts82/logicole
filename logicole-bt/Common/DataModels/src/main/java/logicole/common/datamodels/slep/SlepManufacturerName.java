package logicole.common.datamodels.slep;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.PersistedEntity;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepManufacturerName extends PersistedEntity {

	private String manufacturerName;
	private Date updatedDate;
	private String updatedBy;
	
	public String getManufacturerName() {
		return manufacturerName;
	}
	public void setManufacturerName(String manufacturerName) {
		this.manufacturerName = manufacturerName;
	}
	public Date getUpdatedDate() {
		return updatedDate;
	}
	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}
	public String getUpdatedBy() {
		return updatedBy;
	}
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
}
