package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.collection.CollectionValidationResult;

public interface ICollectionValidator<T> {
    CollectionValidationResult validateBeforeUpsert(T recordToUpsert);
}
