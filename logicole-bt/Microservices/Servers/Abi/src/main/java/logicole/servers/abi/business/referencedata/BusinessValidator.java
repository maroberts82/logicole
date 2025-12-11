package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.BusinessDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class BusinessValidator extends BaseManager implements ICollectionValidator<Business> {
    @Inject
    private BusinessDao businessDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(Business recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String manufacturerName = recordToUpsert.businessName.trim();
            String prefix = recordToUpsert.prefix.trim().toUpperCase();

            if (prefix.length() > 5){
                result.validationMessages.add("Prefix must be not be more than 5 characters.");
            }
            if (StringUtil.isEmptyOrNull(manufacturerName) ) {
                result.validationMessages.add("Record must contain a value for Business Name.");
            } else {
                Business existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : businessDao.findById(id);
                Business recordThatMatches = businessDao.getBusinessByName(manufacturerName);
                if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                    if (recordThatMatches != null) {
                        result.validationMessages.add("A record with a business name of '" + manufacturerName + "' already exists.");
                    }
                } else if (recordThatMatches != null && recordThatMatches._id != null && !recordThatMatches.getId().equals(id)) {
                    result.validationMessages.add("A record with a searchWord of '" + manufacturerName + "' already exists.");
                }
            }

        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }

    public CollectionValidationResult validateBeforeBusinessUpsert(Business recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();

        if (recordToUpsert != null) {
            if (StringUtil.isEmptyOrNull(recordToUpsert.businessName) ) {
                result.validationMessages.add("Record must contain a value for Business Name.");
            }

        } else {
            throw new ValidationException("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }

    public void checkForBusinessNameDuplicates(Business business, List<String> associatedNamesToIgnore){

        if (businessDao.isBusinessNameDuplicate(business)){
            throw new ValidationException("Business Name is a duplicate");
        }
        if (business.associatedBusinessNames != null) {
            for (String name : business.associatedBusinessNames) {
                if (associatedNamesToIgnore != null && associatedNamesToIgnore.contains(name)){
                    continue;
                }
                if (businessDao.isAssociateBusinessNameDuplicate(name, business._id)) {
                    throw new ValidationException(name + " is a duplicate business name and may not be associated");
                }

                if (business.businessName.equalsIgnoreCase(name)){
                    throw new ValidationException(name + " is a duplicate of this business name and may not be associated");
                }

                int count = 0;
                for (String compare: business.associatedBusinessNames){
                    if (name.equalsIgnoreCase(compare)){
                        count++;
                    }
                }
                if ( count > 1){
                    throw new ValidationException(name + " is a duplicate associated business name");
                }
            }
        }
    }
}
