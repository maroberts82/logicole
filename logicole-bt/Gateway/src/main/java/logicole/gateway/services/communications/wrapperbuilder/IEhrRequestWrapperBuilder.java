package logicole.gateway.services.communications.wrapperbuilder;

import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.general.exception.ApplicationException;

public interface IEhrRequestWrapperBuilder {

    EhrRequestWrapper buildWrapper(EhrRequest request) throws ApplicationException;
}
