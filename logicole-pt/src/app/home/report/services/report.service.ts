import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {ReportApiService} from './report-api.service';
import {ViewReportParameters} from '../models/view-report-parameters.model';

@Injectable()
export class ReportService {

  public jasperReport: any;
  public viewReportParameters: ViewReportParameters;

  constructor(private logger: LoggerService,
              private reportApiService: ReportApiService) {}

  public loadJasperReport() {
    return this.getJasperReport(this.viewReportParameters.module, this.viewReportParameters.reportName, this.viewReportParameters.reqData,  this.viewReportParameters.format);
  }

  public getJasperReport(module: string, reportName: string, reqData: Object, format: string) {
    return this.reportApiService.getJasperReport(module, reportName, reqData, format );
  }

  public setJasperReportParameters(module: string, reportName: string, reqData: Object, format: string): void {
    this.viewReportParameters = new ViewReportParameters();
    this.viewReportParameters.module = module;
    this.viewReportParameters.reportName = reportName;
    this.viewReportParameters.format = format;
    this.viewReportParameters.reqData = reqData;
  }





}
