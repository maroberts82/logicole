import {of} from 'rxjs';


export class ReportApiServiceMock  {

  constructor() {
  }

  public getJasperReport(module: string, reportName: string, reqData: Object, format: string) {
    return of();
  }
}
