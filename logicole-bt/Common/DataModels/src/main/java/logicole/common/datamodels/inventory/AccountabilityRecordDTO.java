package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountabilityRecordDTO {

   public  InventoryRecord issuingCustomerRecord;
   public  InventoryRecord receivingCustomerRecord;
   public  AccountabilityLog transferFromAccountabilityLog;
   public  AccountabilityLog transferToAccountabilityLog;
   public AccountabilityRecordDTO () {}
}
