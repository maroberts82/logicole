import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {Installation} from '../models/installation.model';
import {Site} from '../models/site.model';
import {GeoLocation} from '../models/geo-location.model';
import {InstallationSiteApiService} from './installation-site-api.service';
import {BehaviorSubject, Observable} from 'rxjs';
import {LcDataWrapperComponent} from '@lc-common-components';
import {DatePipe} from '@angular/common';
import {FacilitySummary} from '../models/facility-summary.model';

@Injectable({
  providedIn: 'root'
})
export class InstallationSiteService {

  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';
  public activeInstallations: Array<Installation> = [];
  public inactiveInstallations: Array<Installation> = [];
  public allInstallations: Array<Installation> = [];
  public allInstallationList: Array<Installation> = [];
  public selectedInstallationStatus: string = this.ACTIVE;
  public currentInstallations: Array<Installation> = [];
  public currentInstallation: Installation = new Installation();
  public selectedInstallations: Array<Installation> = [];
  public currentInstallationPosition: number = 0;
  public editingAnyInstallationComponent: boolean = false;

  public activeSites: Array<Site> = [];
  public inactiveSites: Array<Site> = [];
  public allSites: Array<Site> = [];
  public selectedSiteStatus: string = this.ACTIVE;
  public currentSites: Array<Site> = [];
  public currentSite: Site = new Site();
  public currentTab: string = 'installation';
  public installationsWrapperComponent: LcDataWrapperComponent;
  public areInstallationsLoading: boolean = false;
  public sitesWrapperComponent: LcDataWrapperComponent;
  public areSitesLoading: boolean = false;
  public allFacilities: FacilitySummary[] = [];
  public siteFacilitiesLoadedSuccessfully: boolean = false;
  public loadingInstallationForSite: boolean = false;
  public countSitesForInstallation: number = 0;
  public loadingSites: boolean = false;
  public sitesLoadedSuccessfully: boolean = false;
  public maxDate: Date = new Date();

  public currentSiteList: Array<Site> = [];
  public allSiteList: Array<Site> = [];
  public selectedSiteList: Array<Site> = [];
  public currentSitePosition: number = 0;
  public editingAnySiteComponent: boolean = false;

  public refreshSiteManagementDataRequired$ = new BehaviorSubject<boolean>(false);
  public refreshInstallationManagementDataRequired$ = new BehaviorSubject<boolean>(false);

  public loc: GeoLocation;

  constructor(private logger: LoggerService, private datepipe: DatePipe,
              public installationSiteApiService: InstallationSiteApiService) {
    // this.currentInstallation.name = 'test';  // to make ng test happy
    // this.currentSite.name = 'test';  // to make ng test happy
  }

  public loadInstallations() {
    this.areInstallationsLoading = true;
    this.activeInstallations = [];
    this.inactiveInstallations = [];
    this.allInstallations = [];
    this.installationSiteApiService.getAllInstallations().subscribe(installations => {
      for (const installation of installations) {
        if (installation.isRecordActive) {
          this.activeInstallations.push(installation);
        } else {
          this.inactiveInstallations.push(installation);
        }
        this.allInstallations.push(installation);
      }

      this.selectedInstallationStatus = this.ACTIVE;
      this.currentInstallations = this.activeInstallations;
      this.installationsWrapperComponent.populateDataList(this.currentInstallations);
      this.areInstallationsLoading = false;
    });
  }

  public loadSites() {
    this.areSitesLoading = true;
    this.activeSites = [];
    this.inactiveSites = [];
    this.allSites = [];
    this.installationSiteApiService.getAllSites().subscribe(sites => {
      for (const site of sites) {
        if (site.isRecordActive) {
          this.activeSites.push(site);
        } else {
          this.inactiveSites.push(site);
        }
        this.allSites.push(site);
      }

      this.selectedSiteStatus = this.ACTIVE;
      this.currentSites = this.activeSites;
      this.sitesWrapperComponent.populateDataList(this.currentSites);
      this.areSitesLoading = false;
    });
  }

  public isDateValid(dateValue?: Date): boolean {
    let isValidDate: boolean = false;
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date' && date <= this.maxDate) {
      isValidDate = true;
    }
    return isValidDate;
  }

  public isCloseDateValid(createdDate?: Date, closeDate?: Date): boolean {
    let isValidDate: boolean = false;
    if ((createdDate !== null && createdDate !== undefined) && (closeDate !== null && closeDate !== undefined)) {
      const date = new Date(this.datepipe.transform(closeDate, 'MM/dd/yyyy'));
      const setCreatedDate = createdDate.getTime();
      const setCloseDate = closeDate.getTime();
      if (this.isDateValid(date) && setCloseDate > setCreatedDate) {
        isValidDate = true;
      }
    }
    return isValidDate;
  }

  public getAllSites(filtered?: boolean): Observable<Site[]> {
    return this.installationSiteApiService.getAllSites(filtered);
  }

  public getInstallationById(installationId): Observable<Installation> {
    return this.installationSiteApiService.getInstallationById(installationId);
  }

  public selectInstallation(item) {
    this.currentInstallation = item;
  }

  public saveInstallation() {

  }

  public deleteInstallation() {

  }

  public getInstallationForSite(site: Site) {
    return this.installationSiteApiService.getInstallationForSite(site);
  }

  public getLocationCoordinate(arrayLocation: number) {
    this.loc = this.currentSite.geoLocation;
    let val: string;
    if (this.loc && this.loc.coordinates) {
      val = this.loc.coordinates[arrayLocation];
    }
    return val;
  }

  public setInstallationStatusFilter(status: string) {
    if (this.ACTIVE === status) {
      this.currentInstallations = this.activeInstallations;
    } else if (this.INACTIVE === status) {
      this.currentInstallations = this.inactiveInstallations;
    } else {
      this.currentInstallations = this.allInstallations;
    }
    this.selectedInstallationStatus = status;
    this.installationsWrapperComponent.populateDataList(this.currentInstallations);
  }

  public setSiteStatusFilter(status: string) {
    if (this.ACTIVE === status) {
      this.currentSites = this.activeSites;
    } else if (this.INACTIVE === status) {
      this.currentSites = this.inactiveSites;
    } else {
      this.currentSites = this.allSites;
    }
    this.selectedSiteStatus = status;
    this.sitesWrapperComponent.populateDataList(this.currentSites);
  }
}
