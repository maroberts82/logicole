import {PackageUploadSummary} from './package-upload-summary.model';

export class PackageUploadHistory {
  public summaryList: PackageUploadSummary[];

  constructor(obj?: any) {
    this.summaryList = obj && obj.summaryList || [];
  }
}
