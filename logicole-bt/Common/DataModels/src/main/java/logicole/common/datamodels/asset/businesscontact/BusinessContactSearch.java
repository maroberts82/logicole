package logicole.common.datamodels.asset.businesscontact;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.user.PhoneNumber;

import java.util.List;

public class BusinessContactSearch {
        public String id;
        public String name;
        public String division;
        public List<EBusinessContactType> types;
        public String contactName;
        public String address;
        public PhoneNumber phoneNumber;
        public String managedBy;
        public String skill;
        public MonetaryValue defaultLaborRate;
        public Boolean isActive = true;
        public String status;
        public Integer numberOfPersonnel;
        public List<String> allContactNames;
        public List<String> allContactDivisions;
        public List<String> allContactPhoneNumbers;
}
