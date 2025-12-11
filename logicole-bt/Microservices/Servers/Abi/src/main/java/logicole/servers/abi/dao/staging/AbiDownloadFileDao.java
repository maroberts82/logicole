package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.AbiDownloadFile;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;

@Dependent
public class AbiDownloadFileDao extends BaseAbiDao<AbiDownloadFile> {

    public AbiDownloadFileDao() {
        super(AbiDownloadFile.class, "abiDownloadFile", true);
    }
}
