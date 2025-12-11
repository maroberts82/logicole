import {Injectable} from '@angular/core';
import {UtilService} from '../../../services/util.service';
import {FacilityService} from './facility.service';
import {FacilityApiService} from './facility-api.service';
import {InstallationSiteService} from './installation-site.service';
import {InstallationSiteApiService} from './installation-site-api.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {concatMap, filter, map, shareReplay, take, takeUntil, tap} from 'rxjs/operators';
import {Observable, Subject} from 'rxjs';
import {FacilitySummary} from '../models/facility-summary.model';
import {NotificationService} from '@lc-services/*';
import {InstallationContainer, SiteContainer} from '../models/location-hierarchy.container';
import {LocationHierarchy} from '../common/real-property.base';
import {FacilityMeasurement} from '../models/facility-measurement.model';
import {MeasurementTypesEnum} from '../models/measurement-types.enum';
import {Facility} from '../models/facility.model';
import {mapOrgRefIdAndName} from '../common/real-property-utils';
import {Site} from '../models/site.model';
import {RouteConstants} from '@lc-constants/*';
import {FormGroup} from '@angular/forms';

@Injectable({
  providedIn: 'root'
})
export class LocationHierarchyService {
  private installations$: Observable<InstallationContainer[]>;
  constructor(private _utilService: UtilService,
              private _facilityService: FacilityService,
              private _facilityApiService: FacilityApiService,
              private _installationSiteService: InstallationSiteService,
              private _installationSiteApiService: InstallationSiteApiService,
              private _navigationService: StateNavigationService,
              private _notificationService: NotificationService) {
  }
  get utilService() { return this._utilService; }
  get facilityService() { return this._facilityService; }
  get facilityApiService() { return this._facilityApiService; }
  get installationSiteService() { return this._installationSiteService; }
  get installationSiteApiService() { return this._installationSiteApiService; }
  get navigationService() { return this._navigationService; }
  get notificationService() { return this._notificationService; }

  public getInstallations(): Observable<InstallationContainer[]> {
      this.installations$ =  this.installationSiteApiService.getAllInstallations(true)
        .pipe(
          map(installations => {
            const installationList: InstallationContainer[] = [];
            for (let i = 0; i < installations.length && installations[i].isRecordActive; i++) {
              installationList.push({
                name: installations[i].name,
                value: installations[i].id,
                installation: installations[i]
              } as InstallationContainer);
            }
            return installationList;
          }),
          shareReplay(1),
          take(1),
        );
      return this.installations$;
  }

  public getSites(installationId: string, destroy$: Subject<boolean>): Observable<SiteContainer[]> {
    return this.installationSiteApiService.getSitesForInstallation(installationId, true)
      .pipe(
        map(sites => {
          const siteList: SiteContainer[] = [];
          for (let i = 0; i < sites.length && sites[i].isRecordActive; i++) {
            // Map orgId and name
            this.mapOrgIdAndName(sites[i]);
            siteList.push({
              name: sites[i].rpsuid + ' - ' + sites[i].name,
              value: sites[i].rpsuid,
              site: sites[i]
            } as SiteContainer);
          }
          return siteList;
        }),
        takeUntil(destroy$),
      );
  }

  public getSite(siteId: string, destroy$: Subject<boolean>): Observable<SiteContainer[]> {
    return this.installationSiteApiService.getSiteById(siteId)
      .pipe(
        map(site => {
          const siteList: SiteContainer[] = [];
          if (site) {
            // Map orgId and name
            this.mapOrgIdAndName(site);
            siteList.push({
              name: site.rpsuid + ' - ' + site.name,
              value: site.rpsuid,
              site: site
            } as SiteContainer);
          }
          return siteList;
        }),
        takeUntil(destroy$),
      );
  }

  public getFacilitySummaries(siteId: string, destroy$: Subject<boolean>): Observable<FacilitySummary[]> {
    return this.facilityApiService.getActiveFacilitiesBySiteId(siteId)
      .pipe(
        takeUntil(destroy$),
      );
  }

  public loadLocationHierarchy(facilityRefId: string): Observable<LocationHierarchy> {
    const locationHierarchy = new LocationHierarchy({installation: null, facility: null, site: null, loadingLocationHierarchy: true});
    return this.facilityApiService.getFacilityById(facilityRefId)
      .pipe(
        tap(facility => {
          locationHierarchy.facility = facility;
          this.facilityService.setSelectedFacility(facility);
          return facility;
        }),
        concatMap(facility => this.installationSiteApiService.getSiteByUid(facility.siteRef.rpsuid)),
        tap(site => {
          locationHierarchy.site = site;
          this.facilityService.selectedSiteOnFacilityManagementView = site;
          this.installationSiteService.currentSite = site;
          return site;
        }),
        concatMap(site => this.installationSiteService.getInstallationForSite(site)),
        map(installation => {
          this.installationSiteService.currentInstallation = installation;
          locationHierarchy.installation = installation;
          locationHierarchy.loadingLocationHierarchy = false;
          return new LocationHierarchy(locationHierarchy);
        }),
      );
  }

  public loadLocationHierarchies(siteId: string, orgId: string, facilityIds: string[], destroy$: Subject<boolean>): Observable<LocationHierarchy[]> {
    const locationHierarchies: LocationHierarchy[] = [];
    return this.facilityService.getFacilitiesBySiteAndOrg(siteId, orgId, 'ALL', destroy$)
      .pipe(
        tap(facilities => {
          facilities.forEach(facility => {
            if (facilityIds.some(id => id === facility.id)) {
              locationHierarchies.push({facility: facility as Facility, site: null, installation: null});
            }
          });
          return locationHierarchies;
        }),
        concatMap(_ => this.installationSiteApiService.getSiteById(siteId)),
        tap(site => {
          for (let i = 0; i < locationHierarchies.length; i++) {
            locationHierarchies[i].site = site;
          }
          this.facilityService.selectedSiteOnFacilityManagementView = site;
          this.installationSiteService.currentSite = site;
          return this.installationSiteService.currentSite = site;
        }),
        concatMap(_ => this.installationSiteService.getInstallationForSite(this.installationSiteService.currentSite)),
        map(installation => {
          for (let i = 0; i < locationHierarchies.length; i++) {
            locationHierarchies[i].installation = installation;
            locationHierarchies[i].loadingLocationHierarchy = false;
          }
          this.installationSiteService.currentInstallation = installation;
          return locationHierarchies;
        }),
        takeUntil(destroy$)
      );
  }

  public loadLocationHierarchyForSite(siteRefId: string): Observable<LocationHierarchy> {
    const locationHierarchy = new LocationHierarchy({installation: null, facility: null, site: null, loadingLocationHierarchy: true});
    return this.installationSiteApiService.getSiteById(siteRefId)
      .pipe(
        tap(site => {
          locationHierarchy.site = site;
          this.facilityService.selectedSiteOnFacilityManagementView = site;
          this.installationSiteService.currentSite = site;
          return site;
        }),
        concatMap(site => this.installationSiteService.getInstallationForSite(site)),
        map(installation => {
          this.installationSiteService.currentInstallation = installation;
          locationHierarchy.installation = installation;
          locationHierarchy.loadingLocationHierarchy = false;
          return new LocationHierarchy(locationHierarchy);
        }),
      );
  }

  public getPrimaryFacilityMeasurement(facilityId: string): Observable<FacilityMeasurement> {
    return this.facilityApiService.getFacilityMeasurementByFacilityId(facilityId)
      .pipe(
        filter(facilityMeasurements => facilityMeasurements && facilityMeasurements.length > 0),
        map(facilityMeasurements => facilityMeasurements.find(facilityMeasurement => facilityMeasurement.measurementTypeRef.name === MeasurementTypesEnum.Primary),
      )
    );
  }

  public convertFacilityToFacilitySummary(facility: Facility): FacilitySummary {
    const facilitySummary = new FacilitySummary();
    facilitySummary.id = facility.id;
    facilitySummary.siteRef = facility.siteRef;
    facilitySummary.name = facility.name;
    facilitySummary.facilityNumber = facility.facilityNumber;
    facilitySummary.facilityRpuid = facility.facilityRpuid;
    facilitySummary.yearBuilt = facility.yearBuilt;
    facilitySummary.isFacilityActive = facility.isFacilityActive;
    facilitySummary.facilityType = (facility.facilityTypeRef) ? facility.facilityTypeRef.name : '';
    facilitySummary.constructionType = (facility.constructionTypeRef) ? facility.constructionTypeRef.title : '';
    facilitySummary.assetType = (facility.rpaTypeRef) ? facility.rpaTypeRef.title : '';
    facilitySummary.commandClaimantCode = (facility.rpaCommandClaimantRef) ? facility.rpaCommandClaimantRef.description : '';
    facilitySummary.serviceAgencyCode = (facility.categoryCodeRef) ? facility.categoryCodeRef.name : '';

    // TODO: Measurement, include primaryUnitOfMeasureValue & primaryUnitOfMeasurEuomCode in Facility model

    facilitySummary.interestType = (facility.rpaInterestTypeRef) ? facility.rpaInterestTypeRef.title : '';
    facilitySummary.managedByNodeRef = (facility.managedByNodeRef) ? facility.managedByNodeRef : undefined;
    return facilitySummary;
  }

  private mapOrgIdAndName(site: Site) {
    if (site.managedByNodeRef) {
      site.managedByNodeRef.map((managedByNodeRef => managedByNodeRef.orgIdAndName = mapOrgRefIdAndName(managedByNodeRef)));
    }
  }

  public goToFacilityDetails(facility?: Facility) {
    if (facility) {
      this.facilityService.setSelectedFacility(facility);
    }
    this.facilityService.setFacilityActiveTab('relatedRecords');
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_VIEW); // Facility Details page
  }

  public goToInstallationDetails() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
  }

  public goToSiteDetails() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
  }

  public isFormValid(form: FormGroup) {
    if (!form.valid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormGroupValidationError(form));
      return false;
    } else {
      return true;
    }
  }
}
