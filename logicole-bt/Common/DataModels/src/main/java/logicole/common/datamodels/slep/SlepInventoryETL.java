package logicole.common.datamodels.slep;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(value=JsonInclude.Include.ALWAYS, content=JsonInclude.Include.ALWAYS)
@JsonIgnoreProperties(value = {"action", "refHash", "modifiedDate"})
@JsonPropertyOrder({ "id", "updatedDate" })
public class SlepInventoryETL extends SlepInventory {

	public SlepInventoryETL() {}
	
	public SlepInventoryETL(SlepInventory inventory) {
		setId(inventory.getId());
		updatedDate = inventory.updatedDate;
		updatedBy =  inventory.updatedBy;
		certifiedDate = inventory.certifiedDate;
		certifiedBy = inventory.certifiedBy;
		slepDodaacRef = inventory.slepDodaacRef;
		
		if ( inventory.slepLotNumbers == null || inventory.slepLotNumbers.isEmpty() ) {
			slepLotNumbers =  Arrays.asList(new InventoryLotNumber());
		}
		else {
			slepLotNumbers = inventory.slepLotNumbers;
		}
		
	}
}
