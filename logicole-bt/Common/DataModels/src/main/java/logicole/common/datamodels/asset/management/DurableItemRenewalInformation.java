package logicole.common.datamodels.asset.management;

import java.util.ArrayList;
import java.util.List;

public class DurableItemRenewalInformation {
    public Integer additionalRenewalDays;
    public List<String> durableItemIdsToRenewList = new ArrayList<>();
}
