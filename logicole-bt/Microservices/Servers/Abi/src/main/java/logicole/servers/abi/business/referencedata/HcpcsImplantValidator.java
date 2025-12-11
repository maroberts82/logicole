package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.HcpcsImplant;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.HcpcsImplantDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Locale;
import java.util.regex.Pattern;

@ApplicationScoped
public class HcpcsImplantValidator extends BaseManager implements ICollectionValidator<HcpcsImplant> {
    @Inject
    private HcpcsImplantDao hcpcsImplantDao;
    final String regex = "^[A-V\\d][\\d]{4}";

    @Override
    public CollectionValidationResult validateBeforeUpsert(HcpcsImplant recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String hcpcsCode = recordToUpsert.hcpcsCode;

            if (!Pattern.matches(regex, hcpcsCode)) {
                result.validationMessages.add("An Hcpcs Code Should be 1 Alphanumeric between A-V followed by 4 numeric characters");
            }

            if (!hcpcsCode.equals(hcpcsCode.toUpperCase(Locale.ENGLISH))){
                result.validationMessages.add("Hcpcs Code Alphabet Character must be Upper Case.");
            }

            if ( StringUtil.isEmptyOrNull(hcpcsCode)  ){
                result.validationMessages.add("Record must contain value for Hcpcs Code");
            } else {
                HcpcsImplant existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : hcpcsImplantDao.findById(id);
                boolean isAlreadyImplant = hcpcsImplantDao.isImplant(hcpcsCode);

                if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                    if (isAlreadyImplant) {
                        result.validationMessages.add("A record with an Hcpcs Code of '" + hcpcsCode + "' already exists.");
                    }
                } else if ( (isAlreadyImplant) && (!existingRecord.hcpcsCode.equalsIgnoreCase(hcpcsCode)) ) {
                    result.validationMessages.add("A record with an Hcpcs Code of '" + hcpcsCode + "' already exists.");
                }
            }
        } else {
            result.validationMessages.add("Hcpcs Code Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
