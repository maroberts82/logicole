package logicole.common.datamodels.slep;

import java.util.ArrayList;
import java.util.List;

public class SlepNsnStatus {

        public static final String ACTIVE =  "ACTIVE";
        public static final String TESTABLE = "TESTABLE";
        public static final String INACTIVE = "INACTIVE";

        public List<String> getSlepNsnStatusList(){
                List<String> slepNsnStatusList = new ArrayList<String>();

                slepNsnStatusList.add(ACTIVE);
                slepNsnStatusList.add(TESTABLE);
                slepNsnStatusList.add(INACTIVE);

                return slepNsnStatusList;
        }

}
