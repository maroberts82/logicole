package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.filemanager.FileManager;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingFacilityAttachment extends PersistedEntity {
    public String siteDodaac;
    public String installationName;
    public String rpsuid;
    public String siteName;
    public String dmlssFacilitySerial;
    public String facilityNumber;
    public String facilityName;
    public String facilityRpuid;
    public String fileName;
    public String fileSerial;
    public String fileType;
    public String fileSize;
    public String filePath;
    public Date fileDate;

    public FileManager fileManager;
}
