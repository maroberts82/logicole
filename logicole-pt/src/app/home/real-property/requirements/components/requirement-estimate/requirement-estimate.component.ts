import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {RequirementsService} from '../../../services/requirements.service';
import {Subject, Subscription} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {RequirementLookupApiService} from '../../../services/requirements-lookup-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {RequirementEstimate} from '../../models/requirement-estimate.model';
import {RequirementOverhead} from '../../models/requirement-overhead.model';
import {RequirementExecutionMethodRef} from '../../models/requirement-execution-method-ref.model';
import {RequirementFundingSourceRef} from '../../models/requirement-funding-source.model';
import {Requirement} from '../../models/requirement.model';
import {SelectOption} from '../../../../../models/select-option.model';
import {ButtonTypeEnum, LcCurrencyInputComponent, LcMessageBox2Component} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {FormGroupError} from '../../../../../models/form-group-error.model';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-requirement-estimate',
  templateUrl: './requirement-estimate.component.html'
})
export class RequirementEstimateComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public newRequirement: boolean = false;
  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean;

  @Output() public saveEstimateDetailsClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveValidationClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveOverheadCostClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public estimateChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  public editingEstimateDetails: boolean = false;
  public editingEstimateCost: boolean = false;
  public editingOverheadCost: boolean = false;
  public editingValidation: boolean = false;

  private editingEstimateCostSubscription: Subscription;

  public estimateCollapsed: boolean = false;
  public costCollapsed: boolean = false;
  public overheadCollapsed: boolean = false;
  public validationCollapse: boolean = false;

  public estimateSourceTypeList: string[];
  public loadingEstimateSourceTypesList: boolean = false;
  public overheadCostTypeList: string[];
  public loadingEstimateOverheadCostList: boolean = false;

  public executionMethodsRefList: RequirementExecutionMethodRef[] = [];
  public executionMethodsOptionList: SelectOption[];
  public loadingExecutionMethods: boolean = false;
  public selectedExecutionMethod: string;

  public fundingSourcesRefList: RequirementFundingSourceRef[] = [];
  public fundingSourcesOptionList: SelectOption[];
  public loadingFundingSources: boolean = false;
  public selectedFundingSource: string;
  public costSubtotal: number = 0;
  public costAdjustedSubtotal: number = 0;
  public totalFundedCost: number = 0;
  public totalOverheadCost: number = 0;
  public totalCost: number = 0;

  public hasUpdateValidationPermission: boolean;
  public hasUpdateEstimateDetailsPermission: boolean;
  public hasUpdateEstimateCostPermission: boolean;
  public hasUpdateOverheadCostPermission: boolean;
  public toEditRequirement: Requirement;

  @ViewChild('requirementEstimateDetailsForm') public requirementEstimateDetailsForm: NgForm;
  @ViewChild('requirementEstimateCostForm') public requirementEstimateCostForm: NgForm;
  @ViewChild('requirementOverheadCostForm') public requirementOverheadCostForm: NgForm;
  @ViewChild('requirementValidationForm') public requirementValidationForm: NgForm;
  @ViewChild('overheadAbsoluteValueInput') public overheadAbsoluteValueInput: LcCurrencyInputComponent;
  @ViewChild('messageBoxOverlay') public messageBoxOverlay: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'medium',
    allowBackdropClickToClose: false
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsService: RequirementsService,
              private requirementsLookupApiService: RequirementLookupApiService,
              public utilService: UtilService,
              public permissionService: PermissionService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.hasUpdateValidationPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_VALIDATION_UPDATE);
    this.hasUpdateEstimateDetailsPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ESTIMATE_DETAILS_UPDATE);
    this.hasUpdateEstimateCostPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ESTIMATE_COST_UPDATE);
    this.hasUpdateOverheadCostPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_OVERHEAD_COST_UPDATE);

    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    } else {
      this.editingEstimateCostSubscription = this.requirementsService.editingEstimateCostChanged$
        .asObservable()
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('estimateCost', value);
        });
    }
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.calculateAllCosts();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      this.toEditRequirement = this.utilService.deepCopy(this.requirement);
      this.calculateAllCosts(this.requirement);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(component: string, value: boolean) {
    switch (component) {
      case 'estimateDetails': this.editingEstimateDetails = value; break;
      case 'estimateCost': this.editingEstimateCost = value; break;
      case 'overheadCost': this.editingOverheadCost = value; break;
      case 'validation': this.editingValidation = value; break;
    }
    this.requirementsService.editingAnyComponent = value;
  }

  public addEstimateCost(): void {
    const newEstimate = new RequirementEstimate();
    if (this.utilService.isArrayNullOrEmpty(this.toEditRequirement.estimateList)){
      this.toEditRequirement.estimateList = [];
    }
    newEstimate.isNewRecord = true;
    this.toEditRequirement.estimateList.push(newEstimate);
  }

  public addOverheadCost(): void {
    const newOverhead = new RequirementOverhead();
    if (this.utilService.isArrayNullOrEmpty(this.toEditRequirement.overheadList)){
      this.toEditRequirement.overheadList = [];
    }
    newOverhead.isNewRecord = true;
    this.toEditRequirement.overheadList.push(newOverhead);
  }

  public cancelEstimateCostEdit(): void {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.requirementsService.setEditing('estimateCost', false);
  }

  public cancelEditEstimateDetails(): void {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing('estimateDetails', false);
  }

  public cancelOverheadCostEdit(): void {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing('overheadCost', false);
  }

  public cancelValidationEdit(): void {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing('validation', false);
  }

  public removeEstimate(index: number): void {
    this.toEditRequirement.estimateList.splice(index, 1);
  }

  public removeOverhead(index: number): void {
    this.toEditRequirement.overheadList.splice(index, 1);
  }

  public editEstimateCost(){
    this.requirementsService.setEditing('estimateCost', true);
    if (this.utilService.isArrayNullOrEmpty(this.toEditRequirement.estimateList)) {
      this.addEstimateCost();
    }
    this.costCollapsed = false;
  }

  public editEstimateDetails(){
    this.loadEstimateDetailsData();
    this.loadExecutionMethods();
    this.loadFundingSources();
    if (this.utilService.isNullOrUndefined(this.toEditRequirement.estimateAdjustmentFactor)) {
      this.toEditRequirement.estimateAdjustmentFactor = 1;
    }
    if (this.toEditRequirement.fundingSourceRef) {
      this.selectedFundingSource = this.toEditRequirement.fundingSourceRef.id;
    }

    if (this.toEditRequirement.executionMethodRef) {
      this.selectedExecutionMethod = this.toEditRequirement.executionMethodRef.id;
    }

    this.setEditing('estimateDetails', true);
    this.estimateCollapsed = false;
  }

  public editOverheadCost(){
    this.loadOverheadCostData();
    if (this.toEditRequirement.overheadList) {
      this.toEditRequirement.overheadList.forEach(overhead => {
        overhead.overheadAbsoluteValue = this.getOverheadAbsoluteValue(overhead, this.toEditRequirement);
      });
    }
    if (this.utilService.isArrayNullOrEmpty(this.toEditRequirement.overheadList)) {
      this.addOverheadCost();
    }
    this.setEditing('overheadCost', true);
    this.overheadCollapsed = false;
  }

  public editValidation() {
    this.setEditing('validation', true);
    this.validationCollapse = false;
  }

  public getEstimateSourceTypes() {
    if (this.utilService.isArrayNullOrEmpty(this.estimateSourceTypeList)) {
      this.loadingEstimateSourceTypesList = true;
      this.requirementsLookupApiService.getRequirementEstimateSourceTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.estimateSourceTypeList = result;
          this.loadingEstimateSourceTypesList = false;
        });
    }
  }

  public getOverheadCostTypes(): void {
    if (this.utilService.isArrayNullOrEmpty(this.overheadCostTypeList)) {
      this.loadingEstimateOverheadCostList = true;
      this.requirementsLookupApiService.getRequirementOverheadTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.overheadCostTypeList = result;
          this.loadingEstimateOverheadCostList = false;
        });
    }
  }

  public getRequirementExecutionMethods(): void {
    if (this.utilService.isArrayNullOrEmpty(this.executionMethodsRefList)) {
      this.loadingExecutionMethods = true;
      this.requirementsLookupApiService.getRequirementExecutionMethods()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.executionMethodsRefList = result;
          this.executionMethodsOptionList = this.executionMethodsRefList.map(executionMethod => {
            return {
              text: executionMethod.code,
              value: executionMethod.id
            };
          });
          this.utilService.sortByName(this.executionMethodsOptionList, 'text');
          this.loadingExecutionMethods = false;
        });
    }
  }

  public getRequirementFundingSources(): void {
    if (this.utilService.isArrayNullOrEmpty(this.fundingSourcesOptionList)) {
      this.loadingFundingSources = true;
      this.requirementsLookupApiService.getRequirementFundingSources()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.fundingSourcesRefList = result;
          this.fundingSourcesOptionList = this.fundingSourcesRefList.map(fundingSource => {
            return {
              text: fundingSource.code,
              value: fundingSource.id
            };
          });
          this.utilService.sortByName(this.fundingSourcesOptionList, 'text');
          this.loadingFundingSources = false;
        });
    }
  }

  public loadEstimateDetailsData() {
    this.getEstimateSourceTypes();
  }

  public loadOverheadCostData(): void {
    this.getOverheadCostTypes();
  }

  public loadExecutionMethods(): void {
    this.getRequirementExecutionMethods();
  }

  public loadFundingSources(): void {
    this.getRequirementFundingSources();
  }

  public saveEstimateCost() {
    if (this.requirementEstimateCostForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementEstimateCostForm));
    } else {
      this.overlayWorkEstimateChanged();
    }
  }

  public overlayWorkEstimateChanged(): void {
    this.totalCost = this.getTotalFundedCost(this.toEditRequirement);
    this.messageBoxOverlay.showDialog();

  }

  public fundingSourceChanged(fundingSourceId: string): void {
    const fundingSourceRef: RequirementFundingSourceRef = this.fundingSourcesRefList.find(type => type.id === fundingSourceId);
    if (fundingSourceRef) {
      this.toEditRequirement.fundingSourceRef = new RequirementFundingSourceRef(fundingSourceRef);
    } else {
      this.toEditRequirement.fundingSourceRef = null;
    }
  }

  public executionMethodChanged(executionMethodId: string): void {
    const executionMethodRef: RequirementExecutionMethodRef = this.executionMethodsRefList.find(type => type.id === executionMethodId);
    if (executionMethodRef) {
      this.toEditRequirement.executionMethodRef = new RequirementExecutionMethodRef(executionMethodRef);
    } else {
      this.toEditRequirement.executionMethodRef = null;
    }
  }

  public onConfirmSaveEstimateDetails(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveEstimateDetailsClicked.emit();
    } else {
      this.saveEstimateDetails(ButtonTypeEnum.OK);
    }
  }

  public saveEstimateDetails(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementEstimateDetailsForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementEstimateDetailsForm));
      } else {
        this.requirementsService.saveEstimateDetails(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.estimateChanges.next(requirement);
            this.setEditing('estimateDetails', false);
          });
      }
    } else {
      this.setEditing('estimateDetails', false);
    }
  }

  public onConfirmSaveOverheadCost(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveOverheadCostClicked.emit();
    } else {
      this.saveOverheadCost(ButtonTypeEnum.OK);
    }
  }

  public saveOverheadCost(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementOverheadCostForm.invalid) {
        let errorMessages: string = '<ul>';
        const formGroupErrors: FormGroupError[] = this.utilService.getValidationErrorArray(this.requirementOverheadCostForm.form);
        formGroupErrors.forEach(error => {
          if (error.controlName.includes('overheadAbsoluteValueText') && this.costAdjustedSubtotal === 0) {
            errorMessages += '<li>Absolute Value invalid. Value must be $0.00 if Costs are $0.00.</li>';
          } else {
            errorMessages += ('<li>' + error.errorMessage + '</li>');
          }
        });
        this.notificationService.errorMsgWithHtml(errorMessages);
      } else {
        if (this.validateOverheadType()) {
          let overheadList: RequirementOverhead[] = [];
          if (!this.utilService.isArrayNullOrEmpty(this.toEditRequirement.overheadList)) {
            overheadList = this.toEditRequirement.overheadList.filter(overhead => !overhead.isMarkedForDelete);
          }
          overheadList.map(overhead => {
            overhead.overheadAbsoluteValue = this.getOverheadAbsoluteValue(overhead, this.toEditRequirement);
          });
          this.toEditRequirement.overheadList = overheadList;
          this.requirementsService.saveEstimateOverhead(this.toEditRequirement)
            .pipe(takeUntil(this.destroy$))
            .subscribe((requirement: Requirement) => {
              this.estimateChanges.next(requirement);
              this.setEditing('overheadCost', false);
            });
        } else {
          this.notificationService.warningMsg('Duplicate overhead types cannot be selected');
        }
      }
    } else {
      this.setEditing('overheadCost', false);
    }
  }

  public onConfirmSaveValidation(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveValidationClicked.emit();
    } else {
      this.saveValidation(ButtonTypeEnum.OK);
    }
  }

  public saveValidation(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementValidationForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementValidationForm));
      } else {
        this.requirementsService.saveEstimateValidation(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.estimateChanges.next(requirement);
            this.setEditing('validation', false);
          });
      }
    } else {
      this.setEditing('validation', false);
    }
  }

  public trackByEstimateCost(index: number, item: RequirementEstimate) {
    return index;
  }

  public trackByOverhead(index: number, item: RequirementOverhead) {
    return index;
  }

  public onOverheadTypeChange(item: RequirementOverhead): void {
    if (item.overheadType === 'Contingency') {
      item.overheadPercentage = 10;
    } else if (item.overheadType === 'Planning and Design') {
      item.overheadPercentage = 0;
    } else if (item.overheadType === 'Supervision, Inspection & Overhead') {
      item.overheadPercentage = 8;
    }
    item.overheadAbsoluteValue = this.getOverheadAbsoluteValue(item, this.toEditRequirement);
  }

  public validateOverheadType(): boolean {
    const overheadTypes = {};
    let isValid: boolean = true;
    for (const overhead of this.toEditRequirement.overheadList) {
      if (overheadTypes[overhead.overheadType]) {
        isValid = false;
        break;
      } else {
        overheadTypes[overhead.overheadType] = true;
      }
    }
    return isValid;
  }

  public overheadValidation(isValid: boolean) {
    if (!isValid && this.costAdjustedSubtotal === 0) {
      this.overheadAbsoluteValueInput.errorDisplayMsg = 'Invalid currency. Value must be $0.00 if Costs are $0.00.';
    }
  }

  public getOverheadAbsoluteValue(item: RequirementOverhead, requirement: Requirement): number {
    let absoluteValue: number = 0;
    if (item.overheadPercentage && item.overheadPercentage > 0) {
      absoluteValue = this.getCostAdjustedSubtotal(requirement) * item.overheadPercentage / 100;
    }
    return absoluteValue;
  }

  public getAbsoluteValueFromPercentChange(item: RequirementOverhead, requirement: Requirement) {
    if (item.overheadPercentage && item.overheadPercentage > 0) {
      item.overheadAbsoluteValue = this.getCostAdjustedSubtotal(requirement) * item.overheadPercentage / 100;
    }

  }

  public getPercentFromAbsoluteValueChange(item: RequirementOverhead, requirement: Requirement) {
    if (item.overheadAbsoluteValue && item.overheadAbsoluteValue > 0) {
      item.overheadPercentage = +(item.overheadAbsoluteValue * 100 / this.getCostAdjustedSubtotal(requirement)).toFixed(2);
    } else {
         item.overheadPercentage = 0;
    }

  }

 public getTotalOverheadCost(requirement: Requirement): number {
    let totalOverheadCost: number = 0;
    if (requirement.overheadList) {
      requirement.overheadList.map(overheadCost => {
        if (requirement.isIncludeOverheadInd) {
          totalOverheadCost += this.getOverheadAbsoluteValue(overheadCost, requirement);
        } else if (overheadCost.overheadType !== 'Planning and Design') {
          totalOverheadCost += this.getOverheadAbsoluteValue(overheadCost, requirement);
        }
      });
    }
    return totalOverheadCost;
  }

  public getCostSubtotal(requirement: Requirement): number {
    let subtotal: number = 0;
    if (requirement && requirement.estimateList) {
      requirement.estimateList
        // Make sure estimate has itemCost & itemQuantity and the estimate is not being deleted before estimating the subtotal
        .filter(estimate => !!estimate && !!estimate.itemCost && !!estimate.itemQuantity && !estimate.isMarkedForDelete)
        .map(estimate => subtotal += estimate.itemCost * estimate.itemQuantity);
    }
    return subtotal;
  }

  public getCostAdjustedSubtotal(requirement: Requirement): number {
    let adjustedSubtotal: number = 0;
    if (requirement.estimateAdjustmentFactor) {
      adjustedSubtotal = this.getCostSubtotal(requirement) * requirement.estimateAdjustmentFactor;
    } else {
      adjustedSubtotal = this.getCostSubtotal(requirement);
    }
    return adjustedSubtotal;
  }

  public getTotalFundedCost(requirement: Requirement): number {
    return this.getCostAdjustedSubtotal(requirement) + this.getTotalOverheadCost(requirement);
  }

  private calculateOverheadAbsoluteValue(requirement: Requirement) {
    const overheadList = requirement.overheadList;
    if (overheadList) {
      overheadList.filter(overhead => !!overhead && !!overhead.overheadPercentage && overhead.overheadPercentage > 0 && !overhead.isMarkedForDelete);
      overheadList.map(overhead => {
        overhead.overheadAbsoluteValue = this.getCostAdjustedSubtotal(requirement) * overhead.overheadPercentage / 100;
      });
    }

    requirement.overheadList = overheadList;
  }

  private calculateAllCosts(value?: Requirement) {
    const requirement = value ? value : this.requirement;
    this.costSubtotal = this.getCostSubtotal(requirement);
    this.costAdjustedSubtotal = this.getCostAdjustedSubtotal(requirement);
    this.totalFundedCost = this.getTotalFundedCost(requirement);
    this.totalOverheadCost = this.getTotalOverheadCost(requirement);
    this.calculateOverheadAbsoluteValue(requirement);
  }

  public closeOverlayWorkEstimateBox(buttonTypeEnum: ButtonTypeEnum) {
    this.messageBoxOverlay.hideDialog();
    this.saveEstimateList(buttonTypeEnum);
  }

  private saveEstimateList(buttonType: ButtonTypeEnum) {
    if (buttonType ===  ButtonTypeEnum.Yes) {
      this.toEditRequirement.estimateWorkAmt = this.totalCost;
    }

    if (!this.utilService.isArrayNullOrEmpty(this.toEditRequirement.estimateList)) {
      this.toEditRequirement.estimateList = this.toEditRequirement.estimateList.filter(estimate => !estimate.isMarkedForDelete);
    }

    this.requirementsService.saveEstimateList(this.toEditRequirement)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requirement => {
        this.estimateChanges.next(requirement);
        this.setEditing('estimateCost', false);
        this.messageBoxOverlay.hideDialog();
      });
  }
}
