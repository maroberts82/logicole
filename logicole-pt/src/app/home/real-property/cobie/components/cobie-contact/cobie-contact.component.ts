import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '../../../../../constants';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {COBieContactImportSummary} from '../../models/cobie-contact-import-summary.model';
import {cloneDeep} from 'lodash';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-cobie-contact',
  templateUrl: './cobie-contact.component.html'
})
export class COBieContactComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;
  @Output() public toggleEditMode: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('cobieContactImportForm') public cobieContactImportForm: NgForm;

  public isEditing: boolean;
  public isLoading: boolean = false;

  public editRow: COBieContactImportSummary = null;

  public contactTypeList: Array<string> = [];
  public contactTypeLoading: boolean = false;

  public allCobieContactImportSummaries: Array<COBieContactImportSummary> = [];
  public displayedCobieContactImportSummaries: Array<COBieContactImportSummary> = [];
  public originalCobieContactImportSummaries: Array<COBieContactImportSummary> = [];

  @ViewChild('cobieContactImportWrapper', {static: true})
  public cobieContactImportWrapper: LcDataWrapperComponent;
  public cobieContactImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieContactImportWrapper',
    title: 'Contacts',
    isInnerObject: true,
    dataFields: [
      {name: 'orgEmail', label: 'Email', sortable: true, filterable: true, exportable: true},
      {name: 'organizationName', label: 'Business Name', sortable: true, filterable: true, exportable: true},
      {name: 'phoneNumber', label: 'Phone Number', sortable: true, filterable: true, exportable: true},
      {name: 'division', label: 'Division', sortable: true, filterable: true, exportable: true},
      {name: 'pocFirstName', label: 'First Name', sortable: true, filterable: true, exportable: true},
      {name: 'pocLastName', label: 'Last Name', sortable: true, filterable: true, exportable: true},
      {name: 'streetAddressLine1', label: 'Street 1', sortable: true, filterable: true, exportable: true},
      {name: 'streetAddressLine2', label: 'Street 2', sortable: true, filterable: true, exportable: true},
      {name: 'city', label: 'City', sortable: true, filterable: true, exportable: true},
      {name: 'state', label: 'State', sortable: true, filterable: true, exportable: true},
      {name: 'zipCode', label: 'Zip Code', sortable: true, filterable: true, exportable: true},
      {name: 'country', label: 'Country', sortable: true, filterable: true, exportable: true},
      {name: 'faxNumber', label: 'Fax Number', sortable: true, filterable: true, exportable: true},
      {name: 'organizationTypeName', label: 'Business Type', sortable: true, filterable: true, exportable: true},
      {name: 'processErrorMessage', label: 'Process Error Message', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieContactImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public canShowEditContacts: boolean = false;
  public canShowProcessContacts: boolean = false;
  public canShowDeleteContacts: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private processContactsHeaderButton: LcHeaderButton = {
    text: 'Process',
    actionId: 'processContacts',
    icon: 'fas fa-plus'
  };

  private deleteContactsHeaderButton: LcHeaderButton = {
    text: 'Delete',
    actionId: 'deleteContacts',
    icon: 'fas fa-trash'
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.canShowAdvancedOptions();
    this.loadCOBieContactImports();
    this.loadBusinessContactTypes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieContactImports(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieContactImportSummariesByFileImportId(this.cobieFileImport.id)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.allCobieContactImportSummaries = response;
            this.cobieContactImportWrapper.populateDataList(this.allCobieContactImportSummaries);
          }
        );
    }
  }

  public loadBusinessContactTypes(): void {
    this.contactTypeLoading = true;

    this.cobieApiService.getBusinessContactTypes()
      .pipe(
        finalize(() => {
          this.contactTypeLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(contactTypeList => {
        this.contactTypeList = contactTypeList;
        this.contactTypeList.sort();
      });
  }

  public isEditingThisRow(record: COBieContactImportSummary): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null || this.isEditing;
  }

  public editContact(cobieContactImportSummary: COBieContactImportSummary): void {
    this.editRow = cobieContactImportSummary;
    this.originalCobieContactImportSummaries = cloneDeep(this.allCobieContactImportSummaries);
    this.setEditing(true);
    this.toggleEditMode.emit(true);
  }

  public cancelContact(): void {
    this.allCobieContactImportSummaries = this.originalCobieContactImportSummaries;
    this.setEditing(false);
    this.toggleEditMode.emit(false);
    this.cobieContactImportWrapper.populateDataList(this.allCobieContactImportSummaries);
  }

  public saveContact(cobieContactImportSummary: COBieContactImportSummary): void {
    if (this.cobieContactImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cobieContactImportForm));
    } else {
      this.saveCOBieContactImport(cobieContactImportSummary);
      this.setEditing(false);
      this.toggleEditMode.emit(false);
    }
  }

  public allDataUpdated(data: COBieContactImportSummary[]): void {
    this.allCobieContactImportSummaries = data || [];
  }

  public dataDisplayUpdated(data: COBieContactImportSummary[]): void {
    this.displayedCobieContactImportSummaries = data || [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'processContacts':
        this.processCOBieContactImports();
        break;
      case 'deleteContacts':
        this.deleteCOBieContactImports();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i: number = 0; i < this.allCobieContactImportSummaries.length; i++) {
      this.allCobieContactImportSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.cobieContactImportWrapper.populateDataList(this.allCobieContactImportSummaries);
  }

  public setEditing(value: boolean): void {
    if (this.isEditing !== value) {
      this.isEditing = value;

      if (value) {
        if (this.canShowProcessContacts || this.canShowDeleteContacts) {
          this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      } else {
        this.editRow = null;

        if (this.canShowProcessContacts || this.canShowDeleteContacts) {
          this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      }
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowEditContacts = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_CONTACT_SAVE);
    this.canShowProcessContacts = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_CONTACT_PROCESS);
    this.canShowDeleteContacts = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_CONTACT_DELETE);

    if (this.canShowProcessContacts || this.canShowDeleteContacts) {
      this.cobieContactImportWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = true;
    this.toggleEditMode.emit(this.isEditing);

    if (this.canShowProcessContacts) {
      this.addHeaderButton(this.processContactsHeaderButton);
    }
    if (this.canShowDeleteContacts) {
      this.addHeaderButton(this.deleteContactsHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = false;
    this.toggleEditMode.emit(this.isEditing);

    this.removeHeaderButton(this.processContactsHeaderButton);
    this.removeHeaderButton(this.deleteContactsHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieContactImportWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieContactImportWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private saveCOBieContactImport(cobieContactImportSummary: COBieContactImportSummary): void {
    this.cobieApiService.saveCOBieContactImportSummary(cobieContactImportSummary)
      .pipe(
        finalize(() => {
          this.loadCOBieContactImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Contact import record successfully saved.');
      });
  }

  private processCOBieContactImports(): void {
    const selectedCobieContactImportIds: string[] = this.getSelectedCOBieContactImportIds();

    if (selectedCobieContactImportIds.length > 0) {
      this.cobieApiService.processCOBieContactImports(selectedCobieContactImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieContactImports();
          }),
          takeUntil(this.destroy$))
        .subscribe((successes) => {
          if (successes === selectedCobieContactImportIds.length) {
              this.notificationService.successMsg('All selected contact records have been queued for processing. Press the refresh button to check status.');
          } else {
            this.notificationService.errorMsg('Some records could not be processed. See table for details.');
          }
        });
    } else {
      this.notificationService.errorMsg('Please select at least one contact.');
    }
  }

  private deleteCOBieContactImports(): void {
    const selectedCobieContactImportIds: string[] = this.getSelectedCOBieContactImportIds();
    if (selectedCobieContactImportIds.length > 0) {
        this.cobieApiService.deleteCOBieContactImports(selectedCobieContactImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieContactImports();
          }),
          takeUntil(this.destroy$))
        .subscribe(() => {
            this.notificationService.successMsg('All selected contact records have been queued for deletion. Press the refresh button to check status.');
        });
    } else {
      this.notificationService.errorMsg('Please select at least one contact.');
    }
  }

  private getSelectedCOBieContactImportIds(): string[] {
    const selectedCobieContactImportIds: string[] = [];
    for (let i: number = 0; i < this.allCobieContactImportSummaries.length; i++) {
      const cobieContactImportSummary: COBieContactImportSummary = this.allCobieContactImportSummaries[i];
      if (cobieContactImportSummary.selected) {
        selectedCobieContactImportIds.push(cobieContactImportSummary.id);
      }
    }

    return selectedCobieContactImportIds;
  }
}
