import {ViewReportParameters} from '../models/view-report-parameters.model';
import {of} from 'rxjs';

export class ReportServiceMock {

  public jasperReport: any;
  public viewReportParameters: ViewReportParameters = new ViewReportParameters();

  constructor() {}

  public loadJasperReport() {
    return of();
  }

  public getJasperReport(module: string, reportName: string, reqData: Object, format: string) {
    return of();
  }

  public setJasperReportParameters(module: string, reportName: string, reqData: Object, format: string): void {
    this.viewReportParameters = new ViewReportParameters();
    this.viewReportParameters.module = module;
    this.viewReportParameters.reportName = reportName;
    this.viewReportParameters.format = format;
    this.viewReportParameters.reqData = reqData;
  }





}
