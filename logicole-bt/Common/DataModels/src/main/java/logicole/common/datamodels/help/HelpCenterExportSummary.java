package logicole.common.datamodels.help;

import java.util.Date;
import java.util.List;

public class HelpCenterExportSummary {
    public String summaryFilename;
    public String dateTimeStr;
    public List<String> details;
    public List<String> discrepancies;
    public List<String> helpContent;
    public List<String> files;

    public String exportSummaryFilename;
    public String importSummaryFilename;
    public String zipFilename;
    public String sourceEnv;
    public String release;
    public String description;
    public String exportDateTimeStr;
    public String importDateTimeStr;
    public Boolean includeDevContent;
    public Date exportDate;
    public Date importDate;
    public List<String> summaryCounts;
    public List<String> exportedRelease;
    public List<String> exportedHelpAsset;
    public List<String> exportedHelpAssetFormat;
    public List<String> exportedFiles;
    public List<String> exportDiscrepancies;
    public List<String> importedRelease;
    public List<String> importedHelpAsset;
    public List<String> importedHelpAssetFormat;
    public List<String> importedFiles;
    public List<String> importDiscrepancies;
    public boolean exportInProgress;
    public boolean importInProgress;
}
