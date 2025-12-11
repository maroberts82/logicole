package logicole.common.servers.business;

import logicole.common.datamodels.general.customfield.*;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@ApplicationScoped
public class CustomFieldUtil {

    public List<CustomFieldValue> buildAvailableCustomFieldValues(List<CustomField> availableCustomFields,
                                                                  List<CustomFieldValue> savedCustomFieldValues) {
        List<CustomFieldValue> customFieldValues = new ArrayList<>();
        if (availableCustomFields != null && availableCustomFields.size() > 0) {
            availableCustomFields.forEach(customField -> {
                CustomFieldValue customFieldValue = new CustomFieldValue();
                CustomFieldRef customFieldRef = new CustomFieldRef();
                customFieldRef.id = customField.getId();
                customFieldRef.label = customField.label;
                customFieldRef.fieldType = customField.fieldType;
                customFieldValue.customFieldRef = customFieldRef;

                if (savedCustomFieldValues != null && savedCustomFieldValues.size() > 0) {
                    CustomFieldValue matchingCustomFieldValue = savedCustomFieldValues.stream()
                            .filter(savedCustomValue -> savedCustomValue.customFieldRef.id.equals(customField.getId())).
                                    findFirst().orElse(null);

                    if (matchingCustomFieldValue != null) {
                        if (customField.fieldType.equals(ECustomFieldType.STRING)
                                && !StringUtil.isEmptyOrNull(matchingCustomFieldValue.valString)) {
                            customFieldValue.valString = matchingCustomFieldValue.valString;
                        } else if (customField.fieldType.equals(ECustomFieldType.DATE)
                                && matchingCustomFieldValue.valDate != null) {
                            customFieldValue.valDate = matchingCustomFieldValue.valDate;
                        } else if (customField.fieldType.equals(ECustomFieldType.INTEGER)
                                && matchingCustomFieldValue.valInteger != null) {
                            customFieldValue.valInteger = matchingCustomFieldValue.valInteger;
                        } else if (customField.fieldType.equals(ECustomFieldType.CURRENCY)
                                && matchingCustomFieldValue.valCurrency != null) {
                            customFieldValue.valCurrency = matchingCustomFieldValue.valCurrency;
                        }
                    }
                }
                customFieldValues.add(customFieldValue);
            });
        }

        return customFieldValues;
    }

    public void stripNullAndEmptyCustomFieldValues(List<CustomFieldValue> customFieldValues) {
        if (customFieldValues != null && customFieldValues.size() > 0) {
            Iterator<CustomFieldValue> iter = customFieldValues.iterator();

            while (iter.hasNext()) {
                CustomFieldValue customFieldValue = iter.next();
                boolean hasNullOrEmptyValue = true;
                if (customFieldValue.customFieldRef.fieldType.equals(ECustomFieldType.STRING)
                        && !StringUtil.isEmptyOrNull(customFieldValue.valString)) {
                    hasNullOrEmptyValue = false;
                } else if (customFieldValue.customFieldRef.fieldType.equals(ECustomFieldType.DATE)
                        && customFieldValue.valDate != null) {
                    hasNullOrEmptyValue = false;
                } else if (customFieldValue.customFieldRef.fieldType.equals(ECustomFieldType.INTEGER)
                        && customFieldValue.valInteger != null) {
                    hasNullOrEmptyValue = false;
                } else if (customFieldValue.customFieldRef.fieldType.equals(ECustomFieldType.CURRENCY)
                        && customFieldValue.valCurrency != null) {
                    hasNullOrEmptyValue = false;
                }

                if (hasNullOrEmptyValue)
                    iter.remove();
            }
        }
    }

}
