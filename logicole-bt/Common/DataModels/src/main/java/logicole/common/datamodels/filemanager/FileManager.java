package logicole.common.datamodels.filemanager;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FileManager extends PersistedEntity {

    public Long fileSize;
    public String filePath;
    public Integer fileHash;
    @JsonIgnore
    public Boolean isManaged;
    @LcJsonFormatDate
    public Date uploadDateTime;
    public String uploadedBy;
    public String uploadedFileName;
    public String nodeId;
    @JsonIgnore
    public byte[] content;
}
