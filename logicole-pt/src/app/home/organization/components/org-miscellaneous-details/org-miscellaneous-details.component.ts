import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {PermissionService} from '../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {OrganizationService} from '../../services/organization.service';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {OrganizationApiService} from '../../services/organization-api.service';

@Component({
  selector: 'lc-org-miscellaneous-details',
  templateUrl: './org-miscellaneous-details.component.html',
  styleUrls: ['./org-miscellaneous-details.component.scss']
})
export class OrgMiscellaneousDetailsComponent implements OnInit, OnDestroy {

  @ViewChild('miscDetailsForm')
  public miscDetailsForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public hasPermission: boolean;
  public isEditing: boolean;
  public isLoading: boolean;
  public newStationId: string;

  constructor(private permissionService: PermissionService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private organizationApiService: OrganizationApiService,
              public organizationService: OrganizationService) {
  }

  private checkPermissions() {
    this.hasPermission = this.permissionService.checkElements(ElementConstants.ORGANIZATION_MANAGEMENT);
  }

  private saveDetails(){
    if (this.miscDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.miscDetailsForm));
      return;
    }

    this.isLoading = true;
    this.organizationApiService.saveOrganizationMiscDetails(this.organizationService.selectedOrganization.id, this.newStationId)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe(__ => {
        this.organizationService.selectedOrganization.stationIdentifier = this.newStationId;
        this.isEditing = false;
        this.notificationService.successMsg("Miscellaneous Details Updated");
      });
  }

  public ngOnInit(): void {
    this.checkPermissions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public onEditButtonClick() {
    if (this.organizationService?.selectedOrganization?.stationIdentifier){
      this.newStationId = this.utilService.deepCopy(this.organizationService.selectedOrganization.stationIdentifier);
    }
    this.isEditing = true;
  }

  public onCancelButtonClick() {
    this.newStationId = null;
    this.isEditing = false;
  }

  public onSaveButtonClick() {
    this.saveDetails();
  }

}
