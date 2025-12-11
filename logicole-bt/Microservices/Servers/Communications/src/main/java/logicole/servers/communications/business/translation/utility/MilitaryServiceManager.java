package logicole.servers.communications.business.translation.utility;

import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MilitaryServiceManager extends BaseManager {

    public String convertMilitaryServiceCode(String code) {
        // DA|DZ,AF|DY,DN|DN,DF|DF
        String milServiceCode;
        switch (code) {
            case "DA":
                milServiceCode = "DZ";
                break;
            case "AF":
                milServiceCode = "DY";
                break;
            case "DN":
                milServiceCode = "DN";
                break;
            case "DF":
                milServiceCode = "DF";
                break;
            default:
                milServiceCode = code;
                break;
        }

        return milServiceCode;

    }
}
