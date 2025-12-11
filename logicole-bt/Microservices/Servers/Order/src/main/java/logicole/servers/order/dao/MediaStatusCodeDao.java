package logicole.servers.order.dao;

import logicole.common.datamodels.order.cart.MediaStatusCode;

import javax.enterprise.context.Dependent;

@Dependent
public class MediaStatusCodeDao extends BaseOrderDao<MediaStatusCode>{
    private static final String COLLECTION_NAME = "MediaStatus";
    public MediaStatusCodeDao(){
        super(MediaStatusCode.class, COLLECTION_NAME);
    }
}
