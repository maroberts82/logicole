import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../services/loader.service';
import {ServicesModule} from '../../../services/services.module';


@Injectable( {providedIn: ServicesModule} )
export class ReportApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REPORT_API, logger, http, authenticationService, loaderService);
  }

  public getJasperReport(module: string, reportName: string, reqData: Object, format: string) {
    return this.post('getReport?module=' + module + '&reportName=' + reportName + '&format=' + format, reqData, false, 'arraybuffer');
  }
}
