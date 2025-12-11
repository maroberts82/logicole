package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.*;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;
import logicole.common.general.util.DateUtil;

import java.util.*;
import java.util.stream.Collectors;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepProject extends PersistedEntity {

    static final String LOT_NUMS_NAME= "slepLotNumbers";
    
	public String projectId;
	public String comment;
	public Double finalFdaCostAmt;
	public Double estimatedFdaCostAmt;
	public Date updatedDate;
	public String updatedBy;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_PATTERN_MDY)
    public Date startDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_PATTERN_MDY)
    public Date endDate;
	
	@JsonUnwrapped
	public ProjectStatus projectStatusRef;
	
	@JsonProperty("lotNumbers")
	public List<ProjectLotNumber> slepLotNumbers;

    public List<String> action = null;

    public List<Attachment> attachments;
    
    public static SlepProject getSlepProject(
            SlepProject projectInfo,
            String updatedBy,
            List<ProjectLotNumber> projectLots,
            ProjectStatus statusDO) {
        
        SlepProject project = new SlepProject();
        
        project.projectId = projectInfo.projectId;
        project.comment = projectInfo.comment;
        project.startDate = projectInfo.startDate;
        
        project.updatedBy = updatedBy;
        project.updatedDate = new Date();
        
        project.slepLotNumbers = projectLots;
        
        project.projectStatusRef = statusDO;
        
        return project;
    }
    
    public static SlepProject getSlepProjectDO(SlepProject another, String updatedBy) {
        SlepProject project = new SlepProject();

    	return SlepProject.getSlepProjectDO(another, project,  updatedBy,  new Date());
    }

    public static SlepProject getSlepProjectDO(SlepProject another, SlepProject project, String updatedBy, Date updatedDate) {
        if (another==null) {
            return null;
        }
     
        project.setId(another.getId());
        
        project.projectId = another.projectId;
        project.comment = another.comment;
        
        project.estimatedFdaCostAmt = another.estimatedFdaCostAmt;
        project.finalFdaCostAmt = another.finalFdaCostAmt;
        
        project.startDate = DateUtil.copyDate(another.startDate);
        project.endDate = DateUtil.copyDate(another.endDate);
        
        
        project.projectStatusRef = ProjectStatus.getProjectStatusDO(another.projectStatusRef);
        
        if (another.slepLotNumbers!=null) {
            project.slepLotNumbers = another.slepLotNumbers.stream()
                    .map(ProjectLotNumber::getProjectLotNumberDO)
                    .collect( Collectors.toList() );
        }
        
        project.updatedBy = updatedBy;
        project.updatedDate = updatedDate;
        project.attachments = another.attachments;
        
        return project;
    }
    
    public boolean removeLotNumber(ProjectLotNumber lot) {
        if (slepLotNumbers==null) {
            return false;
        }
        
        return slepLotNumbers.remove(lot);
    }
    
    public boolean addLotNumber(ProjectLotNumber lot) {
        if (slepLotNumbers==null) {
            slepLotNumbers = new ArrayList<>();
        }
        
        return slepLotNumbers.add(lot);
    }
    
    public boolean removeLotNumbers(List<ProjectLotNumber> lot) {
        if (slepLotNumbers==null) {
            return false;
        }
        
        return slepLotNumbers.removeAll(lot);
    }
    
    public boolean addLotNumbers(List<ProjectLotNumber> lot) {
        if (slepLotNumbers==null) {
            slepLotNumbers = new ArrayList<>();
        }
        
        return slepLotNumbers.addAll(lot);
    }
    
    public void sortLotNumbers() {
        if (slepLotNumbers==null) {
            return;
        }
        
        Collections.sort(slepLotNumbers);
    }
    
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((comment == null) ? 0 : comment.hashCode());
        result = prime * result + ((endDate == null) ? 0 : endDate.hashCode());
        result = prime * result + ((estimatedFdaCostAmt == null) ? 0 : estimatedFdaCostAmt.hashCode());
        result = prime * result + ((finalFdaCostAmt == null) ? 0 : finalFdaCostAmt.hashCode());
        result = prime * result + ((slepLotNumbers == null) ? 0 : slepLotNumbers.hashCode());
        result = prime * result + ((projectId == null) ? 0 : projectId.hashCode());
        result = prime * result + ((projectStatusRef == null) ? 0 : projectStatusRef.hashCode());
        result = prime * result + ((startDate == null) ? 0 : startDate.hashCode());
        result = prime * result + ((updatedBy == null) ? 0 : updatedBy.hashCode());
        result = prime * result + ((updatedDate == null) ? 0 : updatedDate.hashCode());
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
        SlepProject other = (SlepProject) obj;
        if (comment == null) {
            if (other.comment != null) {
                return false;
            }
        } else if (!comment.equals(other.comment)) {
            return false;
        }
        if (endDate == null) {
            if (other.endDate != null) {
                return false;
            }
        } else if (!endDate.equals(other.endDate)) {
            return false;
        }
        if (estimatedFdaCostAmt == null) {
            if (other.estimatedFdaCostAmt != null) {
                return false;
            }
        } else if (!estimatedFdaCostAmt.equals(other.estimatedFdaCostAmt)) {
            return false;
        }
        if (finalFdaCostAmt == null) {
            if (other.finalFdaCostAmt != null) {
                return false;
            }
        } else if (!finalFdaCostAmt.equals(other.finalFdaCostAmt)) {
            return false;
        }
        if (slepLotNumbers == null) {
            if (other.slepLotNumbers != null) {
                return false;
            }
        } else if (!slepLotNumbers.equals(other.slepLotNumbers)) {
            return false;
        }
        if (projectId == null) {
            if (other.projectId != null) {
                return false;
            }
        } else if (!projectId.equals(other.projectId)) {
            return false;
        }
        if (projectStatusRef == null) {
            if (other.projectStatusRef != null) {
                return false;
            }
        } else if (!projectStatusRef.equals(other.projectStatusRef)) {
            return false;
        }
        if (startDate == null) {
            if (other.startDate != null) {
                return false;
            }
        } else if (!startDate.equals(other.startDate)) {
            return false;
        }
        if (updatedBy == null) {
            if (other.updatedBy != null) {
                return false;
            }
        } else if (!updatedBy.equals(other.updatedBy)) {
            return false;
        }
        if (updatedDate == null) {
            if (other.updatedDate != null) {
                return false;
            }
        } else if (!updatedDate.equals(other.updatedDate)) {
            return false;
        }
        return true;
    }
}
