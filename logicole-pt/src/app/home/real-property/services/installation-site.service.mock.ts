import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {Installation} from '../models/installation.model';
import {Site} from '../models/site.model';
import {InstallationSiteOrganizationParent} from '../models/installation-site-organization-parent.model';

@Injectable()
export class InstallationSiteServiceMock {

    constructor() {
    }

    public getAllInstallations(): Observable<Installation[]> {
          return of([new Installation()]);
    }

    public getAllSites(): Observable<Site[]> {
        return of([new Site()]);
    }

    public getSiteByiId(siteId: string) {
      return of(new Site());
    }

    public getSiteByUid(rpsuid: string) {
        return of(new Site());
    }

    public updateInstallation(installation: Installation) {
        return of(new Installation());
    }

    public updateSite(site: Site) {
        return of(new Site());
    }

    public createInstallation(parentId: string, installation: Installation) {
        return of(new Installation());
    }

    public getSitesForInstallation(installationId: string): Observable<Site[]> {
      return of([new Site()]);
    }

    public getParentsForInstallation(): Observable<InstallationSiteOrganizationParent[]> {
        return of([new InstallationSiteOrganizationParent()]);
    }

    public createSite(parentId: string, site: Site) {
        return of(new Site());
    }

    public getParentsForSites(): Observable<InstallationSiteOrganizationParent[]> {
        return of([new InstallationSiteOrganizationParent()]);
    }

    public getInstallationForSite(site: Site): Observable<Installation> {
        return of(new Installation());
    }

    public setInstallationActive(installationId: string): Observable<Installation> {
      return of(new Installation());
    }

    public setInstallationInActive(installationId: string): Observable<Installation> {
      return of(new Installation());
    }

    public setSiteActive(siteId: string): Observable<Site> {
        return of(new Site());
    }

    public setSiteInActive(siteId: string): Observable<Site> {
        return of(new Site());
    }

    public deleteInstallation(installationId: string) {
        return true;
    }

    public deleteSite(siteId: string) {
        return true;
    }

    public isInstallationCodeUnique(code: string) {
        return true;
    }

    public isSiteCodeUnique(code: string) {
        return true;
    }

    public isSiteIdUnique(id: string) {
        return true;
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
