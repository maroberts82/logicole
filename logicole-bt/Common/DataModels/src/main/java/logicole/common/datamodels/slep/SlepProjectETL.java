package logicole.common.datamodels.slep;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.ALWAYS, content=JsonInclude.Include.ALWAYS)
@JsonIgnoreProperties(value = {"action", "refHash", "modifiedDate"})
public class SlepProjectETL extends SlepProject {

	public SlepProjectETL() {}
	
	public SlepProjectETL(SlepProject project) {
		if ( project != null ) {
			SlepProject.getSlepProjectDO(project,  this, project.updatedBy, project.updatedDate);
		}
		
		if ( this.slepLotNumbers == null || this.slepLotNumbers.isEmpty() ) {
			this.slepLotNumbers =  Arrays.asList(new ProjectLotNumber());
		}
	}
}
