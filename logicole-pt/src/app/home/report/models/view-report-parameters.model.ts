export class ViewReportParameters {
  public module: string;
  public reportName: string;
  public format: string;
  public reqData: Object;


  constructor(obj?: any);
  constructor(obj: ViewReportParameters) {
    this.module = obj && obj.module || null;
    this.reportName = obj && obj.reportName || null;
    this.format = obj && obj.format || null;
    this.reqData = obj && obj.reqData || null;
  }

}
