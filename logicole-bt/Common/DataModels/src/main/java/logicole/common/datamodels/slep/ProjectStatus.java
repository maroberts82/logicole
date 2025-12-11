package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class ProjectStatus {
	
	public Integer statusCode;
    @JsonProperty("status")
    public String statusDescription;
	
	public ProjectStatus() { }
	
	public ProjectStatus(Integer statusCode, String statusDescription) {
		this.statusCode = statusCode;
		this.statusDescription = statusDescription;
	}
	
	public static ProjectStatus getProjectStatusDO(ProjectStatus another) {
		ProjectStatus status = new ProjectStatus();
		
		status.statusDescription = another.statusDescription;
		status.statusCode = another.statusCode;
		
		return status;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((statusCode == null) ? 0 : statusCode.hashCode());
		result = prime * result + ((statusDescription == null) ? 0 : statusDescription.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		ProjectStatus other = (ProjectStatus) obj;
		if (statusCode == null) {
			if (other.statusCode != null) {
				return false;
			}
		} else if (!statusCode.equals(other.statusCode)) {
			return false;
		}
		if (statusDescription == null) {
			if (other.statusDescription != null) {
				return false;
			}
		} else if (!statusDescription.equals(other.statusDescription)) {
			return false;
		}
		return true;
	}
}
