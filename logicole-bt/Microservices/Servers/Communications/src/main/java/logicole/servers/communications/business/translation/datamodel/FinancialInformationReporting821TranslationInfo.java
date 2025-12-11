package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class FinancialInformationReporting821TranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public List<FinancialInformationReporting821LineItem> lineItems;

    public FinancialInformationReporting821TranslationInfo() {lineItems = new ArrayList<>();}
}
