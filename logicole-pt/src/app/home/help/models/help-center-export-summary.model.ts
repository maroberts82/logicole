
export class HelpCenterExportSummary {
  public summaryFilename: string;
  public dateTimeStr: string;
  public details: string[];
  public discrepancies: string[];
  public helpContent: string[];
  public files: string[];

  public exportSummaryFilename: string;
  public importSummaryFilename: string;
  public zipFilename: string;
  public sourceEnv: string;
  public release: string;
  public description: string;
  public exportDateTimeStr: string;
  public importDateTimeStr: string;
  public includeDevContent: boolean;
  public exportDate: number;
  public importDate: number;
  public summaryCounts: string[];
  public exportedHelpAsset: string[];
  public exportedHelpAssetFormat: string[];
  public exportedFiles: string[];
  public exportDiscrepancies: string[];
  public importedHelpAsset: string[];
  public importedHelpAssetFormat: string[];
  public importedFiles: string[];
  public importDiscrepancies: string[];
  public exportInProgress: boolean;
  public importInProgress: boolean;

  constructor(obj?: any) {
    this.exportSummaryFilename = obj && obj.exportSummaryFilename || null;
    this.importSummaryFilename = obj && obj.importSummaryFilename || null;
    this.zipFilename = obj && obj.zipFilename || null;
    this.sourceEnv = obj && obj.sourceEnv || null;
    this.release = obj && obj.release || null;
    this.description = obj && obj.description || null;
    this.exportDateTimeStr = obj && obj.exportDateTimeStr || null;
    this.importDateTimeStr = obj && obj.importDateTimeStr || null;
    this.includeDevContent = obj && obj.includeDevContent || false;
    this.exportDate = obj && obj.exportDate || null;
    this.importDate = obj && obj.importDate || null;
    this.summaryCounts = obj && obj.summaryCounts || [];
    this.exportedHelpAsset = obj && obj.exportedHelpAsset || [];
    this.exportedHelpAssetFormat = obj && obj.exportedHelpAssetFormat || [];
    this.exportedFiles = obj && obj.exportedFiles || [];
    this.exportDiscrepancies = obj && obj.exportDiscrepancies || [];
    this.importedHelpAsset = obj && obj.importedHelpAsset || [];
    this.importedHelpAssetFormat = obj && obj.importedHelpAssetFormat || [];
    this.importedFiles = obj && obj.importedFiles || [];
    this.importDiscrepancies = obj && obj.importDiscrepancies || [];
    this.exportInProgress = obj && obj.exportInProgress || false;
    this.importInProgress = obj && obj.importInProgress || false;
  }

}
