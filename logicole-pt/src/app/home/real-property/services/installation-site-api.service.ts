import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiService} from '../../../services/api.service';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {Installation} from '../models/installation.model';
import {Site} from '../models/site.model';
import {InstallationSiteOrganizationParent} from '../models/installation-site-organization-parent.model';
import {tap} from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class InstallationSiteApiService extends ApiService {
  private serviceName: string = 'InstallationSiteApiService';

  constructor(private datePipe: DmlesDatePipe,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REALPROPERTY_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getInstallationById(installationId: string): Observable<Installation> {
    return this.get('getInstallationById?id=' + installationId);
  }

  public getAllInstallations(filtered?: boolean): Observable<Installation[]> {
    return this.get('getAllInstallations?filtered=' + filtered).pipe(
      tap(installations => {
        installations.forEach(installation => {
          installation.createdDateFormatted = this.datePipe.transform(installation.createdDate);
          if (installation.isRecordActive) {
            installation.isRecordActiveFormatted = 'Active';
          } else {
            installation.isRecordActiveFormatted = 'Inactive';
          }

          installation.managedByNodeNames = this.getInstallationManagedByNodeNames(installation);
          installation.operationalStatusFormatted = this.getInstallationOperationalStatusCode(installation.operationalStatusRef.code) + ' - ' + installation.operationalStatusRef.definition;
        });
      })
    );
  }

  private getInstallationManagedByNodeNames(installation: Installation): string {
    let managedByNodeNames: string = '';
    if ( installation && installation.managedByNodeRef) {
      for (let i = 0; i < installation.managedByNodeRef.length; i++) {
        managedByNodeNames += installation.managedByNodeRef[i].name + ', ';
      }
    }
    return managedByNodeNames;
  }

  private getSiteManagedByNodeNames(site: Site): string {
    let managedByNodeNames: string = '';
    if ( site && site.managedByNodeRef) {
      for (let i = 0; i < site.managedByNodeRef.length; i++) {
        managedByNodeNames += site.managedByNodeRef[i].name + ', ';
      }
    }
    return managedByNodeNames;
  }

  public getAllSites(filtered?: boolean): Observable<Site[]> {
    if ( filtered === undefined ) {
      filtered = false;
    }
    return this.get('getAllSites?filtered=' + filtered).pipe(
      tap(sites => {
        sites.forEach(site => {
          site.createdDateFormatted = this.datePipe.transform(site.createdDate);
          if (site.isRecordActive) {
            site.isRecordActiveFormatted = 'Active';
          } else {
            site.isRecordActiveFormatted = 'Inactive';
          }
          if (site.operationalStatusRef) {
            site.operationalStatusFormatted = this.getSiteOperationalStatusCode(site.operationalStatusRef.code) + ' - ' + site.operationalStatusRef.definition;
          }

          site.managedByNodeNames = this.getSiteManagedByNodeNames(site);

        });
      })
    );
  }

  public getSiteById(siteId: string): Observable<Site> {
    return this.get('getSiteById?id=' + siteId);
  }

  public getSiteByUid(rpsuid: string): Observable<Site> {
    return this.get('getSiteByUid?rpsuid=' + rpsuid);
  }

  public updateInstallation(installation: Installation): Observable<Installation> {
    return this.post('updateInstallation', installation);
  }

  public updateSite(parentId: string, site: Site): Observable<Site> {
    return this.post('updateSite?organizationParentId=' + parentId, site);
  }

  public createInstallation(installation: Installation): Observable<Installation> {
    return this.post('createInstallation', installation);
  }

  public getSitesForInstallation(installationId: string, filtered?: boolean): Observable<Site[]> {
    return this.get('getSitesForInstallation?installationId=' + installationId + '&filtered=' + filtered).pipe(
      tap(sites => {
        sites.forEach(site => {
          site.createdDateFormatted = this.datePipe.transform(site.createdDate);
          if (site.isRecordActive) {
            site.isRecordActiveFormatted = 'Active';
          } else {
            site.isRecordActiveFormatted = 'Inactive';
          }
          if (site.operationalStatusRef) {
            site.operationalStatusFormatted = this.getSiteOperationalStatusCode(site.operationalStatusRef.code) + ' - ' + site.operationalStatusRef.definition;
          }
          site.managedByNodeNames = this.getSiteManagedByNodeNames(site);
        });
      })
    );
  }

  public getParentsForInstallation(): Observable<InstallationSiteOrganizationParent[]> {
    return this.get('getParentsForInstallations');
  }

  public createSite(parentId: string, site: Site): Observable<Site> {
    return this.post('createSite?organizationParentId=' + parentId, site);
  }

  public getParentsForSites(): Observable<InstallationSiteOrganizationParent[]> {
    return this.get('getParentsForSites');
  }

  public getInstallationForSite(site: Site): Observable<Installation> {
    return this.get('getInstallationForSite?id=' + site.id);
  }

  public setInstallationActive(installationId: string): Observable<Installation> {
    return this.get('setInstallationActive?installationId=' + installationId);
  }

  public setInstallationInActive(installationId: string): Observable<Installation> {
    return this.get('setInstallationInActive?installationId=' + installationId);
  }

  public setSiteActive(siteId: string): Observable<Site> {
    return this.get('setSiteActive?id=' + siteId);
  }

  public setSiteInActive(siteId: string): Observable<Site> {
    return this.get('setSiteInactive?id=' + siteId);
  }

  public deleteInstallation(installationId: string): Observable<boolean> {
    return this.get('deleteInstallation?id=' + installationId);
  }

  public deleteSite(siteId: string): Observable<boolean> {
    return this.get('deleteSite?id=' + siteId);
  }

  public isInstallationCodeUnique(code: string) {
    return this.get('isInstallationCodeUnique?code=' + code);
  }

  public isSiteCodeUnique(code: string) {
    return this.get('isSiteCodeUnique?code=' + code);
  }

  public isSiteIdUnique(id: string) {
    return this.get('isSiteIdUnique?id=' + id);
  }

  public getInstallationOperationalStatusCode(code: string) {
    if (code === 'ACT') {
      return 'Active';
    } else if (code === 'CARE') {
      return 'Caretaker';
    } else if (code === 'CLSD') {
      return 'Closed';
    } else if (code === 'SEMI') {
      return 'Semi-Active';
    } else {
      return '';
    }
  }

  public getSiteOperationalStatusCode(code: string) {
    if (code === 'ACT') {
      return 'Active';
    } else if (code === 'CARE') {
      return 'Caretaker';
    } else if (code === 'CLSD') {
      return 'Closed';
    } else if (code === 'SEMI') {
      return 'Semi-Active';
    } else if (code === 'DISP') {
      return 'Disposed';
    } else if (code === 'ENVH') {
      return 'Environmental Hold';
    } else if (code === 'EXCS') {
      return 'Excess';
    } else if (code === 'NONF') {
      return 'Nonfunctional';
    } else if (code === 'OUTG') {
      return 'Outgranted';
    } else if (code === 'SURP') {
      return 'Surplus';
    } else if (code === 'TBA') {
      return 'To Be Acquired';
    } else {
      return '';
    }
  }
}
