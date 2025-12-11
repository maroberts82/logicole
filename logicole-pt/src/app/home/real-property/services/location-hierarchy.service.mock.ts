import {UtilServiceMock} from '../../../services/util.service.mock';
import {FacilityServiceMock} from './facility.service.mock';
import {FacilityApiServiceMock} from './facility-api.service.mock';
import {InstallationSiteServiceMock} from './installation-site.service.mock';
import {InstallationSiteApiServiceMock} from './installation-site-api.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {Observable, of} from 'rxjs';
import {FacilitySummary} from '../models/facility-summary.model';
import {InstallationContainer, SiteContainer} from '../models/location-hierarchy.container';
import {LocationHierarchy} from '../common/real-property.base';

export class LocationHierarchyServiceMock {
  constructor() { }

  get utilService() { return new UtilServiceMock(); }
  get facilityService() { return new FacilityServiceMock(); }
  get facilityApiService() { return new FacilityApiServiceMock(); }
  get installationSiteService() { return new InstallationSiteServiceMock(); }
  get installationSiteApiService() { return new InstallationSiteApiServiceMock(); }
  get navigationService() { return new StateNavigationServiceMock(); }

  public getInstallations(): Observable<InstallationContainer[]> {
    return of([]);
  }

  public getSites(installationId: string): Observable<SiteContainer[]> {
    return of([]);
  }

  public getFacilities(rpsuid: string): Observable<FacilitySummary[]> {
    return of([]);
  }

  public loadLocationHierarchy(facilityRefId: string): Observable<LocationHierarchy> {
    return of();
  }

  public loadLocationHierarchyForSite(siteRefId: string): Observable<LocationHierarchy> {
    return of();
  }
}
