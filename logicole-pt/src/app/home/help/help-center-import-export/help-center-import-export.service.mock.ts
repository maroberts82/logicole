import {Observable, of} from 'rxjs';
import {HelpCenterExportSummary} from '../models/help-center-export-summary.model';

export class HelpCenterImportExportServiceMock {


  constructor() {
  }

  public getImportedSummary(): Observable<HelpCenterExportSummary> {
    return of();
  }

  public getImportManifestOptions(): Observable<HelpCenterExportSummary[]> {
    return of();
  }

  public importHelpCenterContent(summary: HelpCenterExportSummary): Observable<HelpCenterExportSummary> {
    return of();
  }

  public exportHelpCenterContent(summary: HelpCenterExportSummary): Observable<HelpCenterExportSummary> {
    return of();
  }

}
