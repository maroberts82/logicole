package logicole.common.servers.persistence;

import logicole.common.datamodels.ref.ReferenceObject;

public class DaoForRefsTesting extends BaseMongoDao {

    public <U extends ReferenceObject> DaoForRefsTesting(Class classType,
                                                         String databaseName,
                                                         String collectionName,
                                                         Class<U> refClassType,
                                                         boolean allowDelete) {
        this.classType = classType;
        this.databaseName = databaseName;
        this.collectionName = collectionName;
        this.allowDelete = allowDelete;
        this.refClassType = refClassType;
    }

    @Override
    protected void initializeDatabase() {
        super.setBaseClassFields();
        if (this.refClassType != null) {
            this.refClassName = this.refClassType.getSimpleName();
            super.setRefFieldNames();
        }
    }

}
