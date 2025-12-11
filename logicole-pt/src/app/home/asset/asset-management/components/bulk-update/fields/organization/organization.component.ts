import {Component, OnDestroy, OnInit} from '@angular/core';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {AssetApiService} from '../../../../services/asset-api.service';
import {Subject} from 'rxjs';
import {BusinessContact} from '../../../../../../utilities/business-contacts/models/business-contact.model';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-organization',
  templateUrl: './organization.component.html',
  styles: []
})
export class OrganizationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assessmentOrganizationOptions: Array<string> = [];
  public businessContactsList: Array<BusinessContact> = [];

  public loadingAssessmentOrganizations: boolean = false;
  public pocOptions: Array<string> = [];

  constructor(private utilService: UtilService,
              private assetApiService: AssetApiService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadAssessmentOrganizations();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAssessmentOrganizationChange() {
    this.pocOptions = [];
    this.loadPocs(this.assetManagementBulkUpdateService.conditionAssessmentOrganizationUpdatedValue);
  }

  private loadAssessmentOrganizations(): void {
    this.loadingAssessmentOrganizations = true;
    this.assetApiService.getBusinessContacts(true).pipe(
      tap(() => this.loadingAssessmentOrganizations = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.businessContactsList = this.utilService.sortByName(businessContacts, 'name');

      this.businessContactsList.forEach(businessContact => {
        this.assessmentOrganizationOptions.push(businessContact.name);
      });
    });
  }

  private loadPocs(name: string) {
    if (name) {
      this.pocOptions = new Array<string>();
      this.businessContactsList.forEach(businessContact => {
        if (businessContact.name.toLowerCase() === name.toLowerCase()) {
          businessContact.contacts.forEach(contact => {
            this.pocOptions.push(contact.firstName + ' ' + contact.lastName);
          });
        }
      });
    }
  }
}
