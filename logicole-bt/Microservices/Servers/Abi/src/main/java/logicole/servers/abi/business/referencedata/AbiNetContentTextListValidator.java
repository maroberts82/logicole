package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.datamodels.abi.staging.NetContentTextList;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiNetContentTextListDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AbiNetContentTextListValidator extends BaseManager implements ICollectionValidator<NetContentTextList> {
    @Inject
    private AbiNetContentTextListDao abiNetContentTextListDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(NetContentTextList recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String name = recordToUpsert.name;

            if (StringUtil.isEmptyOrNull(name)) {
                result.validationMessages.add("Record must contain a value for Net Content Text.");
            } else {
                NetContentTextList existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : abiNetContentTextListDao.findById(id);
                NetContentTextList recordWithProductNoun = abiNetContentTextListDao.findNetContentText(name);

                if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                    if (recordWithProductNoun != null) {
                        result.validationMessages.add("A record with name '" + name + "' already exists.");
                    }
                } else if (recordWithProductNoun != null) {
                    if (!recordWithProductNoun.getId().equals(id)) {
                        result.validationMessages.add("A record with name '" + name + "' already exists.");
                    }
                }
            }
        } else {
            result.validationMessages.add("Product Noun record cannot be saved, and may be in an invalid format.");
        }

        return result;
    }
}
