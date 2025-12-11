import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RequestApiService} from '../../services/request-api.service';
import {RequestService} from '../../services/request.service';
import {ContentConstants, RouteConstants} from '@lc-constants/*';
import {EquipmentRecordService} from '../../../equipment-records/services/equipment-record.service';
import {NotificationMessages} from '../../constants/notification-messages';
import {WorkflowLevelStatus} from '../../constants/workflow-level-status';
import {RequestSection} from '../../constants/request-section';
import {CurrentUserProfile, MessageBoxConfiguration, Organization} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {catchError, finalize, takeUntil} from 'rxjs/operators';
import {of, Subject} from 'rxjs';
import {EquipmentInfoComponent} from './equipment-info/equipment-info.component';
import {RequestInfoComponent} from './request-info/request-info.component';
import {CustomerInfoComponent} from './customer-info/customer-info.component';
import {CompAccSupComponent} from './comp-acc-sup/comp-acc-sup.component';
import {SuggestedSourceComponent} from './suggested-source/suggested-source.component';
import {TrainingComponent} from './training/training.component';

@Component({
  selector: 'lc-request-content',
  templateUrl: './request-content.component.html'
})
export class RequestContentComponent implements OnInit, OnDestroy {

  public requestInformationName = RequestSection.REQUEST_INFORMATION;
  public customerInformationName = RequestSection.CUSTOMER_INFORMATION;
  public equipmentInformationName = RequestSection.EQUIPMENT_INFORMATION;
  public suggestedSourcesName = RequestSection.SUGGESTED_SOURCES;
  public compAccSupInfoName = RequestSection.COMP_ACC_SUP_PARTS;
  public trainingInfoName = RequestSection.TRAINING_INFORMATION;

  private currentUser: CurrentUserProfile;
  private customerInfoSaving: boolean = false;
  private equipmentInfoSaving: boolean = false;
  private requestInfoSaving: boolean = false;
  private suggSourceSaving: boolean = false;
  private supItemsSaving: boolean = false;
  public saving: boolean = false;
  public submitting: boolean = false;
  private trainingSaving: boolean = false;

  public additionalRequestFieldsNeeded: boolean;
  public compAccSupInfoDisabled: boolean;
  private currentUserOrgId: string = '';
  public customerInfoDisabled: boolean;
  public equipmentInfoDisabled: boolean;
  public requestInfoDisabled: boolean;
  public suggestedSourceDisabled: boolean;
  public trainingDisabled: boolean;
  public traineeTypes: Array<any>;
  public trainingLocations: Array<any>;

  public submittedOn: Date = null;
  public completedOn: Date = null;

  public showReadonly: boolean;

  @ViewChild('requestInfoComponent') public requestInfoComponent: RequestInfoComponent;
  @ViewChild('equipmentInfoComponent') public equipmentInfoComponent: EquipmentInfoComponent;
  @ViewChild('customerInfoComponent') public customerInfoComponent: CustomerInfoComponent;
  @ViewChild('compAccSupComponent') public compAccSupComponent: CompAccSupComponent;
  @ViewChild('suggestedSourceComponent') public suggestedSourceComponent: SuggestedSourceComponent;
  @ViewChild('trainingComponent') public trainingComponent: TrainingComponent;

  @ViewChild('confirmDeleteBox', { static: true }) public confirmDeleteBox: LcMessageBoxComponent;
  public deleteConfirmationBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: true
  };

  @Output() public cancelButtonClicked: EventEmitter<void> = new EventEmitter<void>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private equipmentRecordService: EquipmentRecordService,
              private notificationService: NotificationService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              private loginService: LoginService,
              private utilService: UtilService,
              private navigationService: StateNavigationService) {
    this.currentUser = this.loginService.getCurrentUser();
  }

  public ngOnInit(): void {
    this.subscribeToRequestDataRefresh();
    this.setInitFields();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToRequestDataRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.refreshRequestData$,
      this.setInitFields.bind(this)
    );
  }

  public setInitFields(): void {
    this.loadTraineeTypes();
    this.loadTrainingLocations();
    this.loadOrgNode();
    this.setEditFlags();
    this.determineHistoricalDates();
    this.showReadonly = this.requestService.showReadOnly();
  }

  public edit(): void {
    this.requestService.requestCopy = this.utilService.deepCopy(this.requestService.request);
    this.requestService.isRequestBeingEdited = true;
  }

  public cancelEdit(): void {
    this.requestService.request = this.utilService.deepCopy(this.requestService.requestCopy);
    const hasWorkflowProcessing = !!this.requestService.workflowProcessing;
    this.requestInfoDisabled = hasWorkflowProcessing;
    this.customerInfoDisabled = hasWorkflowProcessing;
    this.equipmentInfoDisabled = hasWorkflowProcessing;
    this.compAccSupInfoDisabled = hasWorkflowProcessing;
    this.suggestedSourceDisabled = hasWorkflowProcessing;
    this.trainingDisabled = hasWorkflowProcessing;
    this.requestService.isRequestBeingEdited = false;
    setTimeout(() => {
      this.requestService.verifyRequest();
    });
  }

  public isCompAccSupFormBeingEdited(): boolean {
    return this.requestService.workflowProcessing &&
      !this.compAccSupInfoDisabled && !this.requestService.showReadOnly();
  }

  public isCompAccSupFormDisabled(): boolean {
    return this.compAccSupInfoDisabled && !!this.requestService.workflowProcessing;
  }

  public isCustomerFormBeingEdited(): boolean {
    return this.requestService.workflowProcessing &&
      !this.customerInfoDisabled && !this.requestService.showReadOnly();
  }

  public isCustomerFormDisabled(): boolean {
    return this.customerInfoDisabled && !!this.requestService.workflowProcessing;
  }

  public isEquipmentInfoFormBeingEdited(): boolean {
    return this.requestService.workflowProcessing &&
      !this.equipmentInfoDisabled && !this.requestService.showReadOnly();
  }

  public isEquipmentInfoFormDisabled(): boolean {
    return this.equipmentInfoDisabled && !!this.requestService.workflowProcessing;
  }

  public isRequestInfoFormBeingEdited(): boolean {
    return this.requestService.workflowProcessing &&
      !this.requestInfoDisabled && !this.requestService.showReadOnly();
  }

  public isRequestInfoFormDisabled(): boolean {
    return this.requestInfoDisabled && !!this.requestService.workflowProcessing;
  }

  public isSuggestedSourceFormBeingEdited(): boolean {
    return this.requestService.workflowProcessing &&
      !this.suggestedSourceDisabled && !this.requestService.showReadOnly();
  }

  public isSuggestedSourceFormDisabled(): boolean {
    return this.suggestedSourceDisabled && !!this.requestService.workflowProcessing;
  }

  public isTrainingFormBeingEdited(): boolean {
    return this.requestService.workflowProcessing &&
      !this.trainingDisabled && !this.requestService.showReadOnly();
  }

  public isTrainingFormDisabled(): boolean {
    return this.trainingDisabled && !!this.requestService.workflowProcessing;
  }

  public resubmit(): void {
    if (this.requestService.isRequestValid()) {
      this.requestApiService.resubmit(this.requestService.request.id)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.submitting = false;
        }))
        .subscribe(request => {
            if (request) {
              this.requestService.refreshRequestData$.next(true);
              this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMIT_SUCCESS);
              this.navigationService.navigateToState(RouteConstants.EQUIPMENT_REQUESTS);
            } else {
              this.notificationService.errorMsg(ContentConstants.ERR_MSG);
            }
          },
          catchError(error => {
            if (error.status === 470) {
              this.requestService.refreshRequestData$.next(true);
              this.notificationService.successMsg(NotificationMessages.REQUEST_SUBMIT_SUCCESS);
            }
            return of();
          })
        );
    } else {
      this.notificationService.errorMsg(this.requestService.missingRequiredEntryMsg);
      this.submitting = false;
    }
  }

  private isRequestValid(): boolean {
    this.requestService.verifyRequest();
    this.requestService.missingRequiredEntryMsg = '';
    if (this.requestInfoComponent.requestInformationForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.requestInfoComponent.requestInformationForm);
      return false;
    } else if (this.customerInfoComponent.customerInfoForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.customerInfoComponent.customerInfoForm);
      return false;
    } else if (!this.isEquipmentInfoFormValid()) {
      return false;
    } else if (this.requestService.supplementaryItemsForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.compAccSupComponent.supplementaryItemsForm);
      return false;
    } else if (!this.requestService.isThereAPrimarySource) {
      this.requestService.missingRequiredEntryMsg = 'Please select one of your Sources of Supply as the \'Primary Source\'';
      return false;
    } else if (this.suggestedSourceComponent.suggestedSourceForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.suggestedSourceComponent.suggestedSourceForm);
      return false;
    } else if (this.trainingComponent.trainingForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.trainingComponent.trainingForm);
      return false;
    } else if (!this.requestService.isAcquisitionCompleted) {
      this.requestService.missingRequiredEntryMsg = 'Documentation is missing in the Acquisition tab';
      return false;
    }
    return true;
  }

  public showButtonBar(): boolean {
    return this.showDeleteButton() || this.showSaveButton() || this.showSubmitButton() || this.showCancelButton() || this.showReSubmitButton();
  }

  public showCancelButton(): boolean {
    return this.requestService.workflowProcessing &&
      this.requestService.workflowProcessing.currentStatus === WorkflowLevelStatus.REWORK &&
      this.requestService.hasCreateEquipRequests;
  }

  public showDeleteButton(): boolean {
    return !this.requestService.workflowProcessing &&
      this.requestService.request.updatedDate &&
      this.requestService.hasCreateEquipRequests;
  }

  public showReady(): boolean {
    return this.requestService.showRequestTabCompleteIcon() && !this.requestService.workflowProcessing && this.requestService.hasCreateEquipRequests;
  }

  public showSaveButton(): boolean {
    return !this.requestService.workflowProcessing &&
      this.requestService.hasCreateEquipRequests;
  }

  public showSubmitButton(): boolean {
    return !this.requestService.workflowProcessing &&
      this.requestService.hasCreateEquipRequests;
  }

  public showReSubmitButton(): boolean {
    return this.requestService.workflowProcessing &&
      this.requestService.workflowProcessing.currentStatus === WorkflowLevelStatus.REWORK &&
      this.requestService.hasCreateEquipRequests;
  }

  public showEditable(): boolean {
    return this.customerInfoDisabled &&
      this.equipmentInfoDisabled &&
      this.compAccSupInfoDisabled &&
      this.requestInfoDisabled &&
      this.suggestedSourceDisabled &&
      this.trainingDisabled &&
      !this.showReadonly;
  }

  public save(): void {
    this.saving = true;
    this.requestService.saveUnsubmittedEquipmentRequest()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.saving = false;
      }))
      .subscribe();
  }

  private isEquipmentInfoFormValid(): boolean {
    if (!this.requestService.verifyRequirement()) {
      this.requestService.missingRequiredEntryMsg = this.generateRequirementFormValidationMsg();
      return false;
    } else if (this.equipmentInfoComponent.equipmentProductsForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.equipmentInfoComponent.equipmentProductsForm);
      return false;
    } else if (!this.requestService.areEquipmentAttachmentsValid()) {
      this.requestService.missingRequiredEntryMsg = 'Equipment Quote is required field';
      return false;
    } else if (!this.requestService.verifyReplacedEquipment()) {
      this.requestService.missingRequiredEntryMsg = this.generateReplacedEquipmentFormValidationMsg();
      return false;
    } else if (this.equipmentInfoComponent.miscForm?.invalid) {
      this.requestService.missingRequiredEntryMsg = this.utilService.getFormValidationError(this.equipmentInfoComponent.miscForm);
      return false;
    }
    return true;
  }

  public generateRequirementFormValidationMsg(): string {
    if (this.equipmentInfoComponent.requirementForm?.invalid) {
      return this.utilService.getFormValidationError(this.equipmentInfoComponent.requirementForm);
    }

    // mecRef is not included in the form, so need to validate it separately
    if (this.utilService.isNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef)) {
      return 'Requirement is required field';
    }
  }

  public generateReplacedEquipmentFormValidationMsg(): string {
    let msgStr: string = '';
    // item.ecn and item.name are not included in the form, so need to validate it separately
    this.requestService.request.requestInformation.replacedItems.forEach(item => {
      if (this.utilService.isStringNullOrEmpty(item.ecn)) {
        msgStr = 'Replacement ECN is required field';
        return msgStr;
      }
      if (this.utilService.isStringNullOrEmpty(item.name)) {
        msgStr = 'Replacement Name is required field';
        return msgStr;
      }
    });

    if (this.equipmentInfoComponent.replacedItemsForm?.invalid) {
      return this.utilService.getFormValidationError(this.equipmentInfoComponent.replacedItemsForm);
    }
    return msgStr;
  }

  public saveRequestCustomerInfo(): void {
    if (this.customerInfoComponent.customerInfoForm.valid) {
      this.customerInfoSaving = true;
      this.requestService.saveRequestCustomerInfo()
        .pipe(takeUntil(this.destroy$))
        .subscribe(successful => {
        if (successful && this.requestService.workflowProcessing) {
          this.customerInfoDisabled = true;
          this.customerInfoSaving = false;
          this.requestService.loadRequestCompletionOptions()
            .pipe(takeUntil(this.destroy$))
            .subscribe();
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.customerInfoComponent.customerInfoForm));
    }
  }

  public saveRequestEquipmentInfo(): void {
    if (this.isEquipmentInfoFormValid()) {
      this.equipmentInfoSaving = true;
      this.requestService.saveRequestEquipmentInfo()
        .pipe(takeUntil(this.destroy$))
        .subscribe(successful => {
          if (successful && this.requestService.workflowProcessing) {
            this.equipmentInfoDisabled = true;
            this.equipmentInfoSaving = false;
            this.requestService.loadRequestCompletionOptions()
              .pipe(takeUntil(this.destroy$))
              .subscribe();
            if (!this.requestService.isSuggestedSourceFormCompleted) {
              this.suggestedSourceDisabled = false;
              this.notificationService.errorMsg('Please update the Suggested Sources');
            }
          }
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.requestService.missingRequiredEntryMsg);
    }
  }

  public saveRequestExtraItems(): void {
    if (this.compAccSupComponent.supplementaryItemsForm.valid && this.requestService.isCompAccSuppliesFormCompleted) {
      this.supItemsSaving = true;
      this.requestService.saveRequestExtraItems()
        .pipe(takeUntil(this.destroy$))
        .subscribe(successful => {
        if (successful && this.requestService.workflowProcessing) {
          this.compAccSupInfoDisabled = true;
          this.supItemsSaving = false;
          this.requestService.loadRequestCompletionOptions()
            .pipe(takeUntil(this.destroy$))
            .subscribe();
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.compAccSupComponent.supplementaryItemsForm));
    }
  }

  public saveRequestInfo(): void {
    if (this.requestInfoComponent.requestInformationForm.valid) {
      this.requestInfoSaving = true;
      this.requestService.saveRequestInfo()
        .pipe(takeUntil(this.destroy$))
        .subscribe(successful => {
        if (successful && this.requestService.workflowProcessing) {
          this.requestInfoDisabled = true;
          this.requestInfoSaving = false;
          this.requestService.loadRequestCompletionOptions()
            .pipe(takeUntil(this.destroy$))
            .subscribe();
          // This data is dependent upon the request type. If that is changed to a specific
          // value then this data below must be entered by the user.
          if (!this.requestService.verifyReplacedEquipment()) {
            this.notificationService.errorMsg('Please identify the equipment that is being replaced in the \'Equipment Information\' section');
            this.equipmentInfoDisabled = false;
          }
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requestInfoComponent.requestInformationForm));
    }
  }

  public saveSourceOfSupplySection(): void {
    this.requestService.verifyAPrimarySourceBeenSet();
    if (this.requestService.isThereAPrimarySource && this.suggestedSourceComponent.suggestedSourceForm.valid) {
      this.suggSourceSaving = true;
      return this.saveRequestSourceOfSupply();
    } else {
      if (!this.requestService.isThereAPrimarySource) {
        this.notificationService.errorMsg('Please select one of your Sources of Supply as the \'Primary Source\'');
      } else if (this.suggestedSourceComponent.suggestedSourceForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.suggestedSourceComponent.suggestedSourceForm));
      }
    }
  }

  private saveRequestSourceOfSupply() {
    this.requestService.saveRequestSourceOfSupply()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
      if (result && this.requestService.workflowProcessing) {
        this.suggestedSourceDisabled = true;
        this.suggSourceSaving = false;
        this.requestService.loadRequestCompletionOptions()
          .pipe(takeUntil(this.destroy$))
          .subscribe();
        return true;
      } else {
        this.suggSourceSaving = false;
        return false;
      }
    });
  }

  public saveRequestTraining(): void {
    if (this.trainingComponent.trainingForm.valid) {
      this.trainingSaving = true;
      this.requestService.saveRequestTraining()
        .pipe(takeUntil(this.destroy$))
        .subscribe(successful => {
        if (successful && this.requestService.workflowProcessing) {
          this.trainingDisabled = true;
          this.trainingSaving = false;
          this.requestService.loadRequestCompletionOptions()
            .pipe(takeUntil(this.destroy$))
            .subscribe();
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.trainingComponent.trainingForm));
    }
  }

  public submit(): void {
    if (this.isRequestValid()) {
      this.requestService.submit()
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.submitting = false;
        }))
        .subscribe(successful => {
          if (successful) {
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_REQUESTS);
          }
        });
    } else {
      this.submitting = false;
      this.notificationService.errorMsgWithHtml(this.requestService.missingRequiredEntryMsg);
    }
  }

  private determineHistoricalDates(): void {
    if (this.requestService.workflowProcessing && this.requestService.workflowProcessing.history) {
      this.submittedOn = this.requestService.workflowProcessing.history[0].when;
      if (this.requestService.workflowProcessing.isCompleted) {
        let len: number = this.requestService.workflowProcessing.history.length;
        if (len > 0) {
          len = len - 1;
        }
        this.completedOn = this.requestService.workflowProcessing.history[len].when;
      }
    }
  }

  private loadOrgNode(): void {
    if (this.currentUser.profile.currentNodeRef) {
      this.requestApiService.getOrganization(this.currentUser.profile.currentNodeRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response: Organization) => {
        this.currentUserOrgId = response.id;
        //if (this.requestService.request.requestInformation.organization == null) {
        //  this.requestService.request.requestInformation.organization = response;
        //}
      });
    } else {
      this.logger.warn('User is not associated with a organization');
    }
  }

  private loadTraineeTypes(): void {
    this.requestApiService.getTraineeTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(types => {
      this.traineeTypes = this.utilService.sortResults(types, 'equipTraineeTypeTx', true);
    });
  }

  private loadTrainingLocations(): void {
    this.requestApiService.getTrainingLocations()
      .pipe(takeUntil(this.destroy$))
      .subscribe(types => {
      this.trainingLocations = this.utilService.sortResults(types, 'trainingLocationTypeTx', true);
    });
  }

  public openCancel(): void {
    this.cancelButtonClicked.emit();
  }

  public openDelete(): void {
    this.confirmDeleteBox.showDialog();
  }

  public confirmDeleteButtonClicked(action: string): void {
    if (action === 'Yes') {
      this.requestService.submitDelete()
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => this.navigationService.navigateTo(RouteConstants.EQUIPMENT_REQUESTS));
    }
  }

  private setEditFlags(): void {
    const setEdit = !!this.requestService.workflowProcessing;
    this.requestInfoDisabled = setEdit;
    this.customerInfoDisabled = setEdit;
    this.compAccSupInfoDisabled = setEdit;
    this.equipmentInfoDisabled = setEdit;
    this.suggestedSourceDisabled = setEdit;
    this.trainingDisabled = setEdit;
  }

}
