package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class TransmitPropertyCommunicationsDao extends BaseCommunicationsDao<TransmitPropertyRecord> {
    private static final String COLLECTION_NAME = "TransmitProperty";

    public TransmitPropertyCommunicationsDao() { super(TransmitPropertyRecord.class, COLLECTION_NAME); }

    public TransmitPropertyRecord getTransmitPropertyRecord() {
        Query<TransmitPropertyRecord> query = getQuery();

        return query.get();
    }

}