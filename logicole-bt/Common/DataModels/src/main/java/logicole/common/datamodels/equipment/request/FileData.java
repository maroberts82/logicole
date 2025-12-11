package logicole.common.datamodels.equipment.request;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class FileData {

    public String id;
    public String fileId;
    public String uploadedFileName;
    @LcJsonFormatDate
    public Date uploadDateTime;
    public String uploadedBy;
    public long fileSize;

}
