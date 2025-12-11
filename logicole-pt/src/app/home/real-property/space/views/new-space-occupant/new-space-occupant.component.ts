import {Component, OnDestroy, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {Occupant} from '../../models/occupant.model';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {SpaceService} from '../../../services/space.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {SpaceApiService} from '../../../services/space-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {Organization} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-new-space-occupant',
  templateUrl: './new-space-occupant.component.html',
  styles: []
})
export class NewSpaceOccupantComponent implements OnInit, OnDestroy {

  public newOccupant: Occupant = new Occupant();

  public loadingSites: boolean;
  public siteList: any[] = [];
  public selectedSite: string = '';

  public loadingDepartments: boolean;
  public departmentList: any[] = [];
  public selectedDepartment: string = '';
  public isNewDepartment: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private installationSiteService: InstallationSiteService,
              private notificationService: NotificationService,
              private spaceApiService: SpaceApiService,
              private spaceService: SpaceService,
              private stateNavigationService: StateNavigationService,
              private organizationService: OrganizationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.organizationService.orgToFind = '';
    this.organizationService.orgsFound = new Array<Organization>();
    this.loadSites();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSiteChanged(siteOption: any): void {
    if (typeof siteOption === 'string') {
      for (let i = 0; i < this.siteList.length; i++) {
        if (this.siteList[i].optionValue === siteOption) {
          this.updateRefsBySite(this.siteList[i]);
          this.loadDepartments(this.siteList[i].id);
          break;
        }
      }
    } else {
      this.updateRefsBySite(siteOption);
      this.loadDepartments(siteOption.id);
    }
  }

  public onDepartmentChanged(event: any): void {
    if (event) {
      this.newOccupant.departmentId = event.departmentId;
      this.newOccupant.departmentName = event.departmentName;
    } else {
      this.newOccupant.departmentId = null;
      this.newOccupant.departmentName = null;
    }
  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          this.newOccupant.managedByNodeRef.name = org.name;
          this.newOccupant.managedByNodeRef.organizationIdentifier = org.organizationIdentifier;
          this.newOccupant.managedByNodeRef.id = org.id;
          this.newOccupant.managedByNodeRef.ancestry = org.ancestry;
        });
    }
  }

  public createOccupant(): void {
    if (this.isValid()) {
      this.newOccupant.isActive = true;
      this.spaceService.createOccupant(this.newOccupant)
        .pipe(takeUntil(this.destroy$))
        .subscribe(createdOccupant => {
          this.spaceService.selectedOccupant = new Occupant(createdOccupant);
          this.spaceService.selectedOccupants = [];
          this.notificationService.successMsg('Occupant ' + this.spaceService.selectedOccupant.customerId + ' has been created');
          this.spaceService.refreshSpaceOccupants$.next(true);
          this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW);
        });
    }
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  private loadSites(): void {
    this.loadingSites = true;
    this.installationSiteService.getAllSites(true)
      .pipe(
        tap(() => {
          this.loadingSites = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(sites => {
        for (const site of sites) {
          if (site.isRecordActive) {
            this.siteList.push({
              optionValue: site.rpsuid + ' - ' + site.name,
              rpsuid: site.rpsuid,
              name: site.name,
       //       orgRef: site.organizationRef,
              id: site.id
            });
          }
        }
      });
  }

  public loadDepartments(siteId: string) {
    this.loadingDepartments = true;
    this.departmentList = [];
    this.spaceApiService.getActiveOccupantsBySite(siteId)
      .pipe(
        tap(() => {
          this.loadingDepartments = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(occupants => {
        for (let i = 0; i < occupants.length; i++) {
          const occupant: Occupant = occupants[i];
          let needsAdded: boolean = true;
          for (let j: number = 0; j < this.departmentList.length; j++) {
            if (this.departmentList[j].departmentId === occupant.departmentId) {
              needsAdded = false;
            }
          }

          if (needsAdded) {
            this.departmentList.push({
              optionValue: occupant.departmentId + ' - ' + occupant.departmentName,
              departmentId: occupant.departmentId,
              departmentName: occupant.departmentName
            });
          }
        }

        this.departmentList = this.utilService.sortByName(this.departmentList, 'departmentId');
      });
  }

  private updateRefsBySite(siteRecord: any): void {
    this.newOccupant.siteRef.name = siteRecord.name;
    this.newOccupant.siteRef.rpsuid = siteRecord.rpsuid;
    if (siteRecord.orgRef) {
      this.newOccupant.managedByNodeRef = siteRecord.orgRef;
    }
    this.newOccupant.siteRef.id = siteRecord.id;
  }

  public isValid(): boolean {
    let valid: boolean = this.managedByValid();
    if (valid === false) {
      this.notificationService.errorMsg('Please provide the Organization that is responsible for this Occupant.');
    }

    if (this.isNewDepartment) {
      for (let i: number = 0; i < this.departmentList.length; i++) {
        if (this.departmentList[i].departmentId === this.newOccupant.departmentId) {
          this.notificationService.errorMsg('A Department with the provided Department Identifier already exists.');
          valid = false;
          break;
        }
      }
    }

    return valid;
  }

  public managedByValid(): boolean {
    let valid: boolean = true;

    if (this.newOccupant.managedByNodeRef === null ||
      !this.newOccupant.managedByNodeRef.id ||
      !this.newOccupant.managedByNodeRef.name ||
      !this.newOccupant.managedByNodeRef.ancestry ||
      !this.newOccupant.managedByNodeRef.organizationIdentifier) {
      valid = false;
    }

    return valid;
  }

  public toggleNewDepartment(): void {
    this.isNewDepartment = !this.isNewDepartment;
  }
}
