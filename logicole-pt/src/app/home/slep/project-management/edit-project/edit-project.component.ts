import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcMessageBoxComponent} from '@lc-common-components';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {LcSlepModalComponent} from '../../components/lc-slep-modal/lc-slep-modal.component';
import {SlepProject} from '../../models/slep-project';
import {SlepApiService} from '../../services/slep-api.service';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {SlepLot} from '../../models/slep-lot';
import {UtilService} from '../../../../services/util.service';
import {Transition} from '@uirouter/core';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {DatePipe} from '@angular/common';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-edit-project',
  templateUrl: './edit-project.component.html'
})
export class EditProjectComponent implements OnInit, OnDestroy {

  @ViewChild('editProjectForm') public editProjectForm: NgForm;
  @ViewChild('massUpdateLotsForm', {static: true}) public massUpdateLotsForm: NgForm;
  @ViewChild('massUpdateDialog', {static: true}) public massUpdateDialog: LcMessageBoxComponent;

  private transitionParams: any;

  public areExistingLotsLoading: boolean = false;
  public isAllSelected: boolean = false;
  public isEditingProjectInfo: boolean = false;
  public isEditingLotInfo: boolean = false;
  public allLotsVerified: boolean = true;
  public isAdvancedOptionsEnabled: boolean = false;

  public slepProject: SlepProject = new SlepProject();

  private markProjectCompleteModal: BsModalRef;

  private maxLotsCanEdit: number = 100;

  private addLotButton: LcHeaderButton = {
    actionId: 'addLot',
    text: 'New',
    icon: 'fas fa-plus',
    isDisabled: this.isEditingProjectInfo || this.isEditingLotInfo,
    tooltipSettings: {
      text: 'Add Lot to Project',
      placement: 'right',
      ariaLabel: 'Add Lot to Project'
    }
  };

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

  private bulkUpdateHeaderButton: LcHeaderButton = {
    text: 'Bulk Update',
    actionId: 'bulkUpdate',
    icon: 'fas fa-edit',
    tooltipSettings: {
      text: ' Select at least one Lot from the table below and then click this button to update Lot Status, Current Expiration Date, FDA Decision text, and/or FDA Decision Date for the selected Lot(s).',
      placement: 'right',
      ariaLabel: ' Select at least one Lot from the table below and then click this button to update Lot Status, Current Expiration Date, FDA Decision text, and/or FDA Decision Date for the selected Lot(s).'
    }
  };

  @ViewChild('editProjectDataWrapperComponent')
  public editProjectDataWrapperComponent: LcDataWrapperComponent;
  public editProjectDataWrapperSettings: LcDataWrapperSettings = {
    id: 'editProjectDataWrapper',
    title: 'Lots Assigned to Project',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
      {name: 'verificationStatus', label: 'Verification Status', filterable: true, sortable: true, exportable: true},
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: true},
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'fdaStatus', label: 'New Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'origExpDateFormatted', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'expDateFormatted', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'newExpDateFormatted', label: 'New Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'fdaDecision', label: 'FDA Decision', filterable: true, sortable: true, exportable: true},
      {name: 'fdaDecisionDateFormatted', label: 'FDA Decision Date', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      sortFields: [
        {name: 'verificationStatus', label: 'Verification Status'},
        {name: 'nsn', label: 'NSN'},
        {name: 'nomenclature', label: 'Nomenclature'},
        {name: 'lotNum', label: 'Lot Number'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'ndc', label: 'NDC'},
        {name: 'status', label: 'Lot Status'},
        {name: 'fdaStatus', label: 'New Lot Status'},
        {name: 'origExpDateFormatted', label: 'Original Expiration Date'},
        {name: 'expDateFormatted', label: 'Current Expiration Date'},
        {name: 'newExpDateFormatted', label: 'New Expiration Date'},
        {name: 'fdaDecision', label: 'FDA Decision'},
        {name: 'fdaDecisionDateFormatted', label: 'FDA Decision Date'}
      ], defaultSortField: 'nsn',
    },
    exportSettings: {
      columns: [
        {
          header: 'Verification Status',
          fieldName: 'verificationStatus'
        },
        {
          header: 'NSN',
          fieldName: 'nsn'
        },
        {
          header: 'Nomenclature',
          fieldName: 'nomenclature'
        },
        {
          header: 'Lot Number',
          fieldName: 'lotNum'
        },
        {
          header: 'Manufacturer',
          fieldName: 'manufacturer'
        },
        {
          header: 'NDC',
          fieldName: 'ndc'
        },
        {
          header: 'Lot Status',
          fieldName: 'status'
        },
        {
          header: 'New Lot Status',
          fieldName: 'fdaStatus'
        },
        {
          header: 'Original Expiration Date',
          fieldName: 'origExpDateFormatted'
        },
        {
          header: 'Current Expiration Date',
          fieldName: 'expDateFormatted'
        },
        {
          header: 'New Expiration Date',
          fieldName: 'newExpDateFormatted'
        },
        {
          header: 'FDA Decision',
          fieldName: 'fdaDecision'
        },
        {
          header: 'FDA Decision Date',
          fieldName: 'fdaDecisionDateFormatted'
        }
      ],
      fileName: 'slepEditProject'
    },
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService,
              private modalService: BsModalService,
              private projectManagementApiService: ProjectManagementApiService,
              public projectManagementStateService: ProjectManagementStateService,
              public slepApiService: SlepApiService,
              private datePipe: DatePipe,
              private dmlssDatePipe: DmlesDatePipe,
              private utilService: UtilService,
              private transition: Transition) {
  }

  public ngOnInit(): void {
    this.allLotsVerified = true;

    this.transitionParams = this.transition.params();
    this.slepProject = this.transitionParams.slepProject;

    if (this.slepProject) {
      this.editProjectDataWrapperSettings.headerButtons.push(this.addLotButton);
      this.editProjectDataWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
      this.projectManagementStateService.createFdaLotStatusArray(this.slepApiService.fdaLotStatusList);
      this.loadLots();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadLots(): void {

    this.areExistingLotsLoading = true;

    this.projectManagementStateService.allLotsToEdit = [];
    this.projectManagementStateService.displayedLotsToEdit = [];
    this.projectManagementStateService.selectedLotsToEdit = [];

    this.projectManagementApiService.getProjectDetails(this.slepProject.projectId, false)
      .pipe(
        finalize(() => {
          this.areExistingLotsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
        this.slepProject = response;
        this.slepProject.assignedLots = this.projectManagementApiService.flattenProjectDetailsData(response);
        this.processResponse();
      });
  }

  public editProjectInfo() {
    this.isEditingProjectInfo = true;
  }

  public saveProjectInfo(): void {

    if (this.isEditProjectFormValid()) {

      this.slepProject.startDate = this.datePipe.transform(this.slepProject.startDate, 'MM/dd/yyyy');
      this.slepProject.endDate = this.datePipe.transform(this.slepProject.endDate, 'MM/dd/yyyy');
      const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.allLotsToEdit);

      this.projectManagementApiService.editProject(data).subscribe(
        () => {
          this.notificationService.successMsg('Edited project information has been submitted.');
          this.isEditingProjectInfo = false;
        }
      );
    }
  }

  public cancelProjectInfo(): void {
    this.isEditingProjectInfo = false;
  }

  public onSelectAllSwitchClick(): void {
    this.projectManagementStateService.allLotsToEdit.forEach(slepLot => slepLot['selected'] = this.isAllSelected);
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.projectManagementStateService.allLotsToEdit.length; i++) {
      this.projectManagementStateService.allLotsToEdit[i].selected = selected;
    }

    this.editProjectDataWrapperComponent.populateDataList(this.projectManagementStateService.allLotsToEdit);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'bulkUpdate':
        this.goToBulkUpdateViewSelectFields();
        break;
      case 'addLot':
        if (this.projectManagementStateService.allLotsToEdit.length === 250) {
          this.notificationService.warningMsg('Project cannot have more than 250 lots. Please remove a lot and try again.');
        } else {
          this.goToAddLotsToExistingProject();
        }
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public editLot(lotToEdit: SlepLot) {
    lotToEdit.isEditing = true;
  }

  public deleteLot(lotToDelete: SlepLot) {

    if (this.projectManagementStateService.allLotsToEdit.length === 1) {
      this.notificationService.warningMsg('Unable to remove last lot, project must have at least 1 lot assigned.');
    } else {

      this.deleteExistingLot(lotToDelete);
      if (lotToDelete.isNew) {
        this.deleteLotFromList(lotToDelete, this.projectManagementStateService.newLotsToAddToExistingProject);
        this.notificationService.successMsg('Lot ' + lotToDelete.lotNum + ' has been removed.');

      } else {
        const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.allLotsToEdit);
        this.projectManagementApiService.editProject(data)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Lot ' + lotToDelete.lotNum + ' has been removed.');
          }, () => {
            this.notificationService.errorMsg('Lot ' + lotToDelete.lotNum + ' could not be removed.');
          });
      }
    }
  }

  public saveLot(lotToSave: SlepLot) {

    if (this.projectManagementStateService.isLotValid(lotToSave, true, false)) {

      const isNew = lotToSave.isNew;

      lotToSave.newExpDateFormatted = this.dmlssDatePipe.transform(lotToSave.newExpDate);
      lotToSave.fdaDecisionDateFormatted = this.dmlssDatePipe.transform(lotToSave.fdaDecisionDate);

      if (isNew) {
        ProjectManagementStateService.setIsNew(lotToSave, this.projectManagementStateService.allLotsToEdit, false);
        ProjectManagementStateService.setIsNew(lotToSave, this.projectManagementStateService.displayedLotsToEdit, false);
      }

      const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.allLotsToEdit);

      this.projectManagementApiService.editProject(data)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Lot ' + lotToSave.lotNum + ' has been saved.');

          if (isNew) {
            this.deleteLotFromList(lotToSave, this.projectManagementStateService.newLotsToAddToExistingProject);
          }

          ProjectManagementStateService.setIsEditing(lotToSave, this.projectManagementStateService.allLotsToEdit, false);
          ProjectManagementStateService.setIsEditing(lotToSave, this.projectManagementStateService.displayedLotsToEdit, false);

          const verificationStatus = this.determineVerificationStatus(lotToSave);
          ProjectManagementStateService.setVerificationStatus(lotToSave, this.projectManagementStateService.allLotsToEdit, verificationStatus);
          ProjectManagementStateService.setVerificationStatus(lotToSave, this.projectManagementStateService.displayedLotsToEdit, verificationStatus);
          ProjectManagementStateService.setNewExpirationDateFormatted(lotToSave, this.projectManagementStateService.displayedLotsToEdit, lotToSave.newExpDateFormatted);
          ProjectManagementStateService.setFDADecisionDateFormatted(lotToSave, this.projectManagementStateService.displayedLotsToEdit, lotToSave.fdaDecisionDateFormatted);

        }, () => {
          this.notificationService.errorMsg('Error updating lot ' + lotToSave.lotNum + '.');
        });
    }
  }

  public cancelEditing(lotToEdit: SlepLot) {
    lotToEdit.isEditing = false;
  }

  public markAsCompleteDisabled(): boolean {
    return !this.slepProject.endDate ||
      !this.slepProject.startDate ||
      !this.slepProject.estimatedFdaCostAmt ||
      !this.slepProject.finalFdaCostAmt ||
      !this.allLotsVerified ||
      this.isEditingProjectInfo ||
      this.setEditingLotInfo();
  }

  public openMarkProjectCompleteModal(): void {
    const initialState = {
      title: 'Mark Project Complete Confirmation',
      body: 'You cannot edit a Project after marking it as complete. Are you sure you want to proceed?',
      buttons: [
        {
          action: 'markProjectComplete',
          text: 'Yes',
          class: 'btn btn-primary'
        },
        {
          action: 'markProjectComplete',
          text: 'Cancel',
          class: 'btn btn-default'
        }
      ],
      parent: this
    };
    this.markProjectCompleteModal = this.modalService.show(LcSlepModalComponent, {initialState});
  }

  public onMarkAsComplete(): void {
    const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.allLotsToEdit);
    data.status = 'Completed Testing';

    this.projectManagementApiService.editProject(data).subscribe(
      () => {
        this.notificationService.successMsg('Project has been marked complete.');
        this.goToProjectManagement();
      }
    );
  }

  public lcModalButtonClicked(action: string, title: string): void {
    if (action === 'markProjectComplete') {
      if (title === 'Yes') {
        this.onMarkAsComplete();
      }
      this.markProjectCompleteModal.hide();
    }
  }

  public goToProjectManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_PROJECT_MANAGEMENT, null, true);
  }

  public goToBulkUpdateViewSelectFields() {
    this.setSelectedSlepLots();
    if (this.projectManagementStateService.selectedLotsToEdit.length === 0) {
      this.notificationService.errorMsg('At least one lot must be selected to do a bulk update.');
      return;
    } else if (this.projectManagementStateService.selectedLotsToEdit.length > this.maxLotsCanEdit) {
      this.notificationService.errorMsg('Only ' + this.maxLotsCanEdit + ' lots can be bulk updated at a time.');
      return;
    } else {
      this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_BULK_UPDATE_PROJECT_LOTS, {'slepProject': this.slepProject});
    }
  }

  public goToAddLotsToExistingProject(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_ADD_LOTS_TO_EXISTING_PROJECT, {'slepProject': this.slepProject});
  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allLotsToEdit = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedLotsToEdit = data.length ? data : [];
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public setEditingLotInfo(): boolean {
    for (let i = 0; i < this.projectManagementStateService.allLotsToEdit.length; i++) {
      if (this.projectManagementStateService.allLotsToEdit[i].isEditing === true) {
        this.isEditingLotInfo = true;
        return true;
      }
    }
    this.isEditingLotInfo = false;
    return false;
  }

  private processResponse() {
    for (let i = 0; i < this.slepProject.assignedLots.length; i++) {
      this.slepProject.assignedLots[i].verificationStatus = this.determineVerificationStatus(this.slepProject.assignedLots[i]);
      this.slepProject.assignedLots[i].expDateFormatted = this.dmlssDatePipe.transform(this.slepProject.assignedLots[i].expDate);
      this.slepProject.assignedLots[i].origExpDateFormatted = this.dmlssDatePipe.transform(this.slepProject.assignedLots[i].origExpDate);
      this.slepProject.assignedLots[i].newExpDateFormatted = this.dmlssDatePipe.transform(this.slepProject.assignedLots[i].newExpDate);
      this.slepProject.assignedLots[i].fdaDecisionDateFormatted = this.dmlssDatePipe.transform(this.slepProject.assignedLots[i].fdaDecisionDate);
      this.projectManagementStateService.allLotsToEdit.push(this.slepProject.assignedLots[i]);
    }
    for (let i = 0; i < this.projectManagementStateService.newLotsToAddToExistingProject.length; i++) {
      this.projectManagementStateService.allLotsToEdit.unshift(this.projectManagementStateService.newLotsToAddToExistingProject[i]);
    }
    if (this.editProjectDataWrapperComponent) {
      this.editProjectDataWrapperComponent.populateDataList(this.projectManagementStateService.allLotsToEdit);
    }
  }

  private isEditProjectFormValid(): boolean {
    let isValid: boolean = false;

    const errorMessage = this.utilService.getFormValidationError(this.editProjectForm);

    if (errorMessage != null) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else if (ProjectManagementStateService.isFutureDate(this.slepProject.endDate)) {
      this.notificationService.warningMsg('Project End Date must be today\'s date or a past date. It cannot be a future date.');
    } else if (ProjectManagementStateService.isFirstDateOlder(this.slepProject.endDate, this.slepProject.startDate, false)) {
      this.notificationService.warningMsg('Project Start Date must be before Project End Date.');
    } else {
      isValid = true;
    }

    return isValid;
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.addHeaderButton(this.bulkUpdateHeaderButton);
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.bulkUpdateHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.editProjectDataWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.editProjectDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private setSelectedSlepLots() {
    this.projectManagementStateService.selectedLotsToEdit = [];
    for (let i: number = 0; i < this.projectManagementStateService.allLotsToEdit.length; i++) {
      const slepLot: SlepLot = this.projectManagementStateService.allLotsToEdit[i];
      if (slepLot.selected) {
        this.projectManagementStateService.selectedLotsToEdit.push(slepLot);
      }
    }
  }

  private determineVerificationStatus(lot): string {
    let verificationStatus: string = '';
    const newLotStatus: string = lot.fdaStatus;
    const newExpDate: string = lot.newExpDate;
    const fdaDecision: string = lot.fdaDecision;
    const fdaDecisionDate: string = lot.fdaDecisionDate;
    const verifiedDate: string = lot.verifiedDate;

    if (newLotStatus != null && newLotStatus !== '' && newLotStatus !== 'TESTING') {
      if (newLotStatus === 'TESTED - EXTENDED' || newLotStatus === 'TESTED - EXTENDED - FINAL. BUDGET TO REPLACE') {
        if (!verifiedDate && newExpDate != null && newExpDate !== '' && fdaDecision != null && fdaDecision !== '' && fdaDecisionDate != null && fdaDecisionDate !== '') {
          verificationStatus = 'Ready To Be Verified';
          this.allLotsVerified = false;
        } else if (!verifiedDate && (newExpDate == null || newExpDate === '' || fdaDecision == null || fdaDecision === '' || fdaDecisionDate == null || fdaDecisionDate === '')) {
          verificationStatus = 'Not Ready To Be Verified';
          this.allLotsVerified = false;
        } else if (verifiedDate && newExpDate != null && newExpDate !== '' && fdaDecision != null && fdaDecision !== '' && fdaDecisionDate != null && fdaDecisionDate !== '') {
          verificationStatus = 'Verified';
        } else {
          verificationStatus = 'Not Ready To Be Verified';
          this.allLotsVerified = false;
        }
      } else if (newLotStatus === 'TESTED - NOT EXTENDED' || newLotStatus === 'FAILED TESTING - RETURN FOR CREDIT OR DESTROY') {
        if (!verifiedDate && fdaDecision != null && fdaDecision !== '' && fdaDecisionDate != null && fdaDecisionDate !== '') {
          verificationStatus = 'Ready To Be Verified';
          this.allLotsVerified = false;
        } else if (!verifiedDate && (fdaDecision == null || fdaDecision === '' || fdaDecisionDate == null || fdaDecisionDate === '')) {
          verificationStatus = 'Not Ready To Be Verified';
          this.allLotsVerified = false;
        } else if (verifiedDate && fdaDecision != null && fdaDecision !== '' && fdaDecisionDate != null && fdaDecisionDate !== '') {
          verificationStatus = 'Verified';
        } else {
          verificationStatus = 'Not Ready To Be Verified';
          this.allLotsVerified = false;
        }
      }

    } else {
      verificationStatus = 'Not Ready To Be Verified';
      this.allLotsVerified = false;
    }

    return verificationStatus;
  }

  private deleteExistingLot(lotToDelete: SlepLot) {
    this.deleteLotFromList(lotToDelete, this.projectManagementStateService.allLotsToEdit);
    this.deleteLotFromList(lotToDelete, this.projectManagementStateService.displayedLotsToEdit);
  }

  private deleteLotFromList(lotToDelete: SlepLot, listToDeleteFrom: SlepLot[]) {
    const index = listToDeleteFrom.findIndex(lot => lot.lotNum === lotToDelete.lotNum);
    listToDeleteFrom.splice(index, 1);
  }
}
