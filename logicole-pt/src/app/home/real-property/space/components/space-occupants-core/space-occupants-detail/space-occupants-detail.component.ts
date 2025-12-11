import {Component, OnDestroy, OnInit} from '@angular/core';
import {InstallationSiteService} from '../../../../services/installation-site.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SpaceService} from '../../../../services/space.service';
import {Occupant} from '../../../models/occupant.model';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {ElementConstants} from '../../../../../../constants';
import {OrganizationService} from '../../../../../organization/services/organization.service';
import {Organization} from '@lc-app-models';
import {SpaceApiService} from '../../../../services/space-api.service';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-space-occupants-detail',
  templateUrl: './space-occupants-detail.component.html',
  styles: []
})
export class SpaceOccupantDetailComponent implements OnInit, OnDestroy {

  public occupantDetailEdit: Occupant;

  public collapsed: boolean = false;
  public editingOccupantDetail: boolean = false;

  public loadingSites: boolean;
  public siteList: any[] = [];
  public selectedSite: string = '';

  public loadingDepartments: boolean;
  public departmentList: any[] = [];
  public selectedDepartment: string = '';
  public isNewDepartment: boolean = false;

  public editOccupantElement: string = ElementConstants.REAL_PROPERTY_SPACE_OCCUPANT_UPDATE;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private installationSiteService: InstallationSiteService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private spaceApiService: SpaceApiService,
              public spaceService: SpaceService,
              private organizationService: OrganizationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.organizationService.orgToFind = '';
    this.organizationService.orgsFound = new Array<Organization>();
    this.loadSites();
    this.loadDepartments(this.spaceService.selectedOccupant.siteRef.id);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
    this.setEditing(false);
  }

  public editOccupantDetailInfo(): void {
    this.collapsed = false;
    this.occupantDetailEdit = new Occupant(this.spaceService.selectedOccupant);

    for (let i: number = 0; i < this.siteList.length; i++) {
      if (this.siteList[i].id === this.occupantDetailEdit.siteRef.id) {
        this.selectedSite = this.siteList[i].rpsuid + ' - ' + this.siteList[i].name;
      }
    }

    for (let i: number = 0; i < this.departmentList.length; i++) {
      if (this.departmentList[i].departmentId === this.occupantDetailEdit.departmentId) {
        this.selectedDepartment = this.departmentList[i].departmentId + ' - ' + this.departmentList[i].departmentName;
      }
    }

    this.setEditing(true);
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
      this.occupantDetailEdit.departmentId = event.departmentId;
      this.occupantDetailEdit.departmentName = event.departmentName;
    } else {
      this.occupantDetailEdit.departmentId = null;
      this.occupantDetailEdit.departmentName = null;
    }
  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          this.occupantDetailEdit.managedByNodeRef.name = org.name;
          this.occupantDetailEdit.managedByNodeRef.organizationIdentifier = org.organizationIdentifier;
          this.occupantDetailEdit.managedByNodeRef.id = org.id;
          this.occupantDetailEdit.managedByNodeRef.ancestry = org.ancestry;
        });
    }
  }

  public cancelEditOccupantDetailInfo(): void {
    this.occupantDetailEdit.managedByNodeRef.name = this.spaceService.selectedOccupant.managedByNodeRef.name;
    this.occupantDetailEdit.managedByNodeRef.organizationIdentifier = this.spaceService.selectedOccupant.managedByNodeRef.organizationIdentifier;
    this.occupantDetailEdit.managedByNodeRef.id = this.spaceService.selectedOccupant.managedByNodeRef.id;
    this.occupantDetailEdit.managedByNodeRef.ancestry = this.spaceService.selectedOccupant.managedByNodeRef.ancestry;
    this.setEditing(false);
  }

  public saveOccupantDetailInfo(): void {
    if (this.isValid()) {
      this.spaceService.updateOccupant(this.occupantDetailEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe(occupantDetail => {
          this.setOccupantDetail(occupantDetail);
          this.notificationService.successMsg('Occupant Details have been updated');
          this.setEditing(false);
          this.spaceService.refreshSpaceOccupants$.next(true);
        });
    }
  }

  public goBack(): void {
    this.navigationService.back();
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
              id: site.id,
              code: site.code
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

  private setOccupantDetail(occupantDetail: Occupant): void {
    this.spaceService.selectedOccupant = occupantDetail;
  }

  private setEditing(value: boolean): void {
    this.editingOccupantDetail = value;
    this.spaceService.editingAnyOccupantComponent = value;
  }

  private updateRefsBySite(siteRecord: any): void {
    this.occupantDetailEdit.siteRef.name = siteRecord.name;
    this.occupantDetailEdit.siteRef.rpsuid = siteRecord.rpsuid;
    this.occupantDetailEdit.siteRef.id = siteRecord.id;
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (this.occupantDetailEdit.managedByNodeRef === null ||
      !this.occupantDetailEdit.managedByNodeRef.id ||
      !this.occupantDetailEdit.managedByNodeRef.name ||
      !this.occupantDetailEdit.managedByNodeRef.ancestry ||
      !this.occupantDetailEdit.managedByNodeRef.organizationIdentifier) {
      this.notificationService.errorMsg('Please provide the Organization that is responsible for this Occupant.');
      valid = false;
    }

    if (this.isNewDepartment) {
      for (let i: number = 0; i < this.departmentList.length; i++) {
        if (this.departmentList[i].departmentId === this.occupantDetailEdit.departmentId) {
          this.notificationService.errorMsg('A Department with the provided Department Identifier already exists.');
          valid = false;
          break;
        }
      }
    }

    return valid;
  }

  public toggleNewDepartment(): void {
    this.isNewDepartment = !this.isNewDepartment;
  }
}
