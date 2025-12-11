package logicole.common.datamodels.inventory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class PickDetailsComparator implements Comparator<PickDetails> {

    public static List<String> sortFields = new ArrayList<String>();

    @Override
    public int compare(PickDetails o1, PickDetails o2) {
        int returnValue = compareField(o1, o2, sortFields.get(0));
        if (returnValue != 0 || sortFields.size() == 1)
            return returnValue;

        returnValue = compareField(o1, o2, sortFields.get(1));
        if (returnValue != 0 || sortFields.size() == 2)
            return returnValue;

        returnValue = compareField(o1, o2, sortFields.get(2));
        return returnValue;
    }

    private int compareField(PickDetails detail1, PickDetails detail2, String filed) {
        int returnValue = 0;
        if (filed.toLowerCase(Locale.ENGLISH).equals("location"))
            returnValue = detail1.locationRef.id.compareTo(detail2.locationRef.id);
        else if (filed.toLowerCase(Locale.ENGLISH).equals("customer"))
            returnValue = detail1.buyerName.compareTo(detail2.buyerName);
        else if (filed.toLowerCase(Locale.ENGLISH).equals("itemid"))
            returnValue = detail1.enterpriseProductIdentifier.compareTo(detail2.enterpriseProductIdentifier);
        else if (filed.toLowerCase(Locale.ENGLISH).equals("itemdesc"))
            returnValue = detail1.itemDescription.compareTo(detail2.itemDescription);
        return returnValue;
    }
}