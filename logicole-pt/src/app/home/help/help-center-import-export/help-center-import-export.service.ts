import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {HelpCenterExportSummary} from '../models/help-center-export-summary.model';

@Injectable({
  providedIn: 'root'
})
export class HelpCenterImportExportService extends ApiService {

  private serviceName: string = 'HelpCenterService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {

    super(ApiConstants.HELP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getImportedSummary(): Observable<HelpCenterExportSummary> {
    return this.get(`getHelpCenterImportedSummary`);
  }

  public getImportManifestOptions(): Observable<HelpCenterExportSummary[]> {
    return this.get(`getHelpCenterImportOptions`);
  }

  public importHelpCenterContent(summary: HelpCenterExportSummary): Observable<HelpCenterExportSummary> {
    return this.post(`importHelpCenterContent`, summary);
  }

  public deleteExportedPackage(summary: HelpCenterExportSummary): Observable<HelpCenterExportSummary> {
    return this.post(`deleteExportedHelpCenterContent`, summary);
  }

  public exportHelpCenterContent(summary: HelpCenterExportSummary): Observable<HelpCenterExportSummary> {
    return this.post(`exportHelpCenterContent`, summary);
  }

}
