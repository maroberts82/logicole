package logicole.common.datamodels.slep;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

import logicole.common.datamodels.PersistedEntity;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepInventory extends PersistedEntity {
	public Date updatedDate;
	public String updatedBy;
	public Date certifiedDate;
	public String certifiedBy;

	public List<String> action = null;

	@JsonUnwrapped
	public SlepDodaacRef slepDodaacRef;
	@JsonProperty("lotNumbers")
	public List<InventoryLotNumber> slepLotNumbers;

    public SlepInventory() { }

    public SlepInventory(SlepDodaac dodaac) {
        slepDodaacRef = (SlepDodaacRef)dodaac.getRef();
        slepLotNumbers = new ArrayList<>();
    }

    public boolean removeLotNumber(InventoryLotNumber lot) {
        if (slepLotNumbers==null) {
            return false;
        }

        return slepLotNumbers.remove(lot);
    }

    public boolean addLotNumber(InventoryLotNumber lot) {
        if (slepLotNumbers==null) {
            slepLotNumbers = new ArrayList<>();
        }

        return slepLotNumbers.add(lot);
    }

    public boolean removeLotNumbers(List<InventoryLotNumber> lot) {
        if (slepLotNumbers==null) {
            return false;
        }

        return slepLotNumbers.removeAll(lot);
    }

    public boolean addLotNumbers(List<InventoryLotNumber> lot) {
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
}
