package logicole.common.datamodels.slep;

import java.util.Date;

import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.codecs.pojo.annotations.BsonProperty;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import logicole.common.general.constants.DateAndTime;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;


public class ProjectLotNumber implements Comparable<ProjectLotNumber> {
    
    @JsonIgnore
    @BsonProperty("id")
    public String id;  // lot number document id
    public String nsn;
    public String lotNum;
    public String fdaDecision;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_PATTERN_MDY)
    public Date fdaDecisionDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_PATTERN_MDY)
    @JsonProperty("newExpDate")
    public Date newExpirationDate;
    public String comment;
    public String verifiedBy;
    public Date verifiedDate;
    
    @BsonIgnore
  	private String fdaStatus;
    @JsonInclude(value=JsonInclude.Include.NON_EMPTY)
    public LotStatus fdaLotStatusRef;
  
    @BsonIgnore
    @JsonInclude(value=JsonInclude.Include.NON_EMPTY)
    public SlepLotNumber lotNumberInfo;
    
    
    public ProjectLotNumber() { }
	
	public ProjectLotNumber(String id, ProjectLotNumber projectLot, LotStatus lotStatusRef) {
		this.id = id;
		
		nsn = projectLot.lotNumberInfo.slepCatalogRef.nsn;
		lotNum = projectLot.lotNumberInfo.lotNum;
		fdaDecision = projectLot.fdaDecision;
		fdaDecisionDate = projectLot.fdaDecisionDate;
		newExpirationDate = projectLot.newExpirationDate;
		comment = projectLot.comment;
		verifiedBy = projectLot.verifiedBy;
		verifiedDate = projectLot.verifiedDate;
		
		this.fdaLotStatusRef = new LotStatus(lotStatusRef.statusCode, lotStatusRef.statusDescription);
	}
	
	public static ProjectLotNumber getProjectLotNumberDO(ProjectLotNumber another) {
		if (another==null) {
			return null;
		}
		
		ProjectLotNumber lotDO = new ProjectLotNumber();
		
		lotDO.id = another.id;
		lotDO.nsn = another.nsn;
		lotDO.lotNum = another.lotNum;
		lotDO.fdaDecision = another.fdaDecision;
		lotDO.comment = another.comment;
		lotDO.verifiedBy = another.verifiedBy;
		
		lotDO.fdaDecisionDate = DateUtil.copyDate(another.fdaDecisionDate);
		lotDO.newExpirationDate = DateUtil.copyDate(another.newExpirationDate);
		lotDO.verifiedDate = DateUtil.copyDate(another.verifiedDate);
		
		lotDO.fdaLotStatusRef = LotStatus.getLotStatus(another.fdaLotStatusRef);
		
		return lotDO;
	}
    

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((comment == null) ? 0 : comment.hashCode());
		result = prime * result + ((fdaDecision == null) ? 0 : fdaDecision.hashCode());
		result = prime * result + ((fdaDecisionDate == null) ? 0 : fdaDecisionDate.hashCode());
		result = prime * result + ((fdaLotStatusRef == null) ? 0 : fdaLotStatusRef.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((lotNum == null) ? 0 : lotNum.hashCode());
		result = prime * result + ((lotNumberInfo == null) ? 0 : lotNumberInfo.hashCode());
		result = prime * result + ((newExpirationDate == null) ? 0 : newExpirationDate.hashCode());
		result = prime * result + ((nsn == null) ? 0 : nsn.hashCode());
		result = prime * result + ((verifiedBy == null) ? 0 : verifiedBy.hashCode());
		result = prime * result + ((verifiedDate == null) ? 0 : verifiedDate.hashCode());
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
		ProjectLotNumber other = (ProjectLotNumber) obj;
		if (comment == null) {
			if (other.comment != null) {
				return false;
			}
		} else if (!comment.equals(other.comment)) {
			return false;
		}
		if (fdaDecision == null) {
			if (other.fdaDecision != null) {
				return false;
			}
		} else if (!fdaDecision.equals(other.fdaDecision)) {
			return false;
		}
		if (fdaDecisionDate == null) {
			if (other.fdaDecisionDate != null) {
				return false;
			}
		} else if (!fdaDecisionDate.equals(other.fdaDecisionDate)) {
			return false;
		}
		if (fdaLotStatusRef == null) {
			if (other.fdaLotStatusRef != null) {
				return false;
			}
		} else if (!fdaLotStatusRef.equals(other.fdaLotStatusRef)) {
			return false;
		}
		if (id == null) {
			if (other.id != null) {
				return false;
			}
		} else if (!id.equals(other.id)) {
			return false;
		}
		if (lotNum == null) {
			if (other.lotNum != null) {
				return false;
			}
		} else if (!lotNum.equals(other.lotNum)) {
			return false;
		}
		if (lotNumberInfo == null) {
			if (other.lotNumberInfo != null) {
				return false;
			}
		} else if (!lotNumberInfo.equals(other.lotNumberInfo)) {
			return false;
		}
		if (newExpirationDate == null) {
			if (other.newExpirationDate != null) {
				return false;
			}
		} else if (!newExpirationDate.equals(other.newExpirationDate)) {
			return false;
		}
		if (nsn == null) {
			if (other.nsn != null) {
				return false;
			}
		} else if (!nsn.equals(other.nsn)) {
			return false;
		}
		if (verifiedBy == null) {
			if (other.verifiedBy != null) {
				return false;
			}
		} else if (!verifiedBy.equals(other.verifiedBy)) {
			return false;
		}
		if (verifiedDate == null) {
			if (other.verifiedDate != null) {
				return false;
			}
		} else if (!verifiedDate.equals(other.verifiedDate)) {
			return false;
		}
		return true;
	}

	@Override
	public int compareTo(ProjectLotNumber o) {
		if ( this.lotNumberInfo == null || o.lotNumberInfo == null )
			return 0;
		
		return this.lotNumberInfo.compareTo(o.lotNumberInfo);
	}

	public String getFdaStatus() {
        if ( fdaLotStatusRef != null )
        	fdaStatus = fdaLotStatusRef.statusDescription;
        
        return fdaStatus;
        
	}

	public void setFdaStatus(String fdaStatus) {
		this.fdaStatus = fdaStatus;
		if ( !StringUtil.isEmptyOrNull(fdaStatus) ) {
			fdaLotStatusRef = new LotStatus();
			fdaLotStatusRef.statusDescription = fdaStatus;
		}
	}
	
}
