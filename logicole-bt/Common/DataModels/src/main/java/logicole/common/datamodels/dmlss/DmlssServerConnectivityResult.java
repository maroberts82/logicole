package logicole.common.datamodels.dmlss;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class DmlssServerConnectivityResult {
    @LcJsonFormatDate
    public Date connectivityDate = new Date();
    public EStatus status = EStatus.Unset;
    public String errorMessage;

    public DmlssServerConnectivityResult(){};

    public DmlssServerConnectivityResult(EStatus status){
        this.status = status;
    };

    public DmlssServerConnectivityResult(EStatus status, String errorMessage){
        this.status = status;
        this.errorMessage = errorMessage;
    };

    public enum EStatus {
        Unset,
        Succeeded,
        Failed
    }
}
