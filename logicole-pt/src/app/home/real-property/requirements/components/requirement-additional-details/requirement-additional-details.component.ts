import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Subject, Subscription} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {RequirementsService} from '../../../services/requirements.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {RequirementTypeRef} from '../../models/requirement-type-ref.model';
import {RequirementCodeRef} from '../../models/requirement-code-ref.model';
import {RequirementCategoryRef} from '../../models/requirement-category-ref.model';
import {RequirementWorkMethodRef} from '../../models/requirement-work-method-ref.model';
import {RequirementLookupApiService} from '../../../services/requirements-lookup-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {MeasurementUnit} from '../../../models/measurement-unit.model';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {SelectOption} from '../../../../../models/select-option.model';
import {FacilitySystemRef} from '../../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {Requirement} from '../../models/requirement.model';
import {TagRef} from '../../../../../models/tag-ref.model';
import {ButtonTypeEnum} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {LcCustomFieldValuesComponent} from '../../../../../common-components/lc-custom-field-values/lc-custom-field-values.component';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {RequirementClasses} from '../../models/requirement-classes.enum';

@Component({
  selector: 'lc-requirement-additional-details',
  templateUrl: './requirement-additional-details.component.html'
})
export class RequirementAdditionalDetailsComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public newRequirement: boolean = false;
  @Input() public creatingPackage: boolean = false;
  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean;

  @Output() public saveRequirementClassificationClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementDescriptionClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementJustificationClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementProgramClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementRequestClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementAreaClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementAuditClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementAdditionalClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementCustomFieldValuesClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public additionalChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  public toEditRequirement = new Requirement();

  public editingRequest: boolean = false;
  public editingArea: boolean = false;
  public editingAudit: boolean = false;
  public editingAdditional: boolean = false;
  public editingCustomFieldValues: boolean = false;
  public editingClassification: boolean = false;
  public editingDescription: boolean = false;
  public editingJustification: boolean = false;
  public editingProgram: boolean = false;

  public maxDecimalPlaces: number = 2;
  public areaCollapsed: boolean = false;
  public classificationCollapsed: boolean = false;
  public descriptionCollapsed: boolean = false;
  public additionalCollapsed: boolean = false;
  public justificationCollapsed: boolean = false;
  public programCollapsed: boolean = false;
  public requestCollapsed: boolean = false;
  public validationCollapsed: boolean = false;

  public primaryFacilitySystemRequired: boolean = false;

  public typeRefList: RequirementTypeRef[];
  public typeRefOptionList: SelectOption[];
  public codeRefList: RequirementCodeRef[];
  public codeRefOptionList: SelectOption[];
  public classList: string[];
  public priorityList: string[];
  public probabilityRefList: string[];
  public programTypeList: string[];
  public programDesignStatusList: string[];
  public criticalityList: string[];
  public hazardSeverityList: string[];
  public categoryRefList: RequirementCategoryRef[];
  public workMethodRefList: RequirementWorkMethodRef[];
  public requirementSourcesList: string[];
  public measurementUnits: MeasurementUnit[];
  public tagRefList: TagRef[] = [];
  public facilitySystemList: FacilitySystemRef[] = [];
  public facilitySystemOptionList: SelectOption[] = [];
  public facilitySubsystemList: FacilitySubsystemRef[] = [];
  public facilitySubsystemOptionList: SelectOption[] = [];
  public customFieldValuesEdit: CustomFieldValue[] = [];

  public selectedFacilitySystem: SelectOption;
  public selectedFacilitySubsystem: SelectOption;
  public requirementCopy: Requirement;

  public loadingTypeRefList: boolean = false;
  public loadingClassList: boolean = false;
  public loadingTagRefList: boolean = false;
  public loadingCodeRefList: boolean = false;
  public loadingPriorityList: boolean = false;
  public loadingProgramTypeList: boolean = false;
  public loadingCriticalityList: boolean = false;
  public loadingHazardSeverityList: boolean = false;
  public loadingProbabilityRefList: boolean = false;
  public loadingCategoryRefList: boolean = false;
  public loadingWorkMethodsRefList: boolean = false;
  public loadingRequirementSourcesList: boolean = false;
  public loadingMeasurementUnits: boolean = false;
  public loadingFacilitySystemList: boolean = false;
  public loadingFacilitySubsystemList: boolean = false;
  public loadingProgramDesignStatus: boolean = false;

  public disableIsFciIndicator: boolean = false;
  public disableLocalProjectNumber: boolean = false;

  public hasUpdateRequestInfoPermission: boolean;
  public hasUpdateDescriptionPermission: boolean;
  public hasUpdateJustificationPermission: boolean;
  public hasUpdateClassificationPermission: boolean;
  public hasUpdateProgramPermission: boolean;
  public hasUpdateAreaAffectedPermission: boolean;
  public hasUpdateAdditionalPermission: boolean;
  public hasUpdateAuditPermission: boolean;

  public editRequirementCustomFieldsElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_CUSTOM_FIELDS_UPDATE;
  @ViewChild('requirementCustomFieldValues') public requirementCustomFieldValues: LcCustomFieldValuesComponent;

  @ViewChild('requirementRequestForm') public requirementRequestForm: NgForm;
  @ViewChild('requirementDescriptionForm') public requirementDescriptionForm: NgForm;
  @ViewChild('requirementAdditionalForm') public requirementAdditionalForm: NgForm;
  @ViewChild('requirementJustificationForm') public requirementJustificationForm: NgForm;
  @ViewChild('requirementClassificationForm') public requirementClassificationForm: NgForm;
  @ViewChild('requirementProgramForm') public requirementProgramForm: NgForm;
  @ViewChild('requirementAreaForm') public requirementAreaForm: NgForm;
  @ViewChild('requirementAuditForm') public requirementAuditForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private editingDescriptionSubscription: Subscription;
  private editingJustificationSubscription: Subscription;

  constructor(public requirementsApiService: RequirementsApiService,
              public requirementsService: RequirementsService,
              private requirementsLookupApiService: RequirementLookupApiService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private realPropertyLookupApiService: RealPropertyLookupApiService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      this.determineIsFciIndicator();
    }
  }

  public ngOnInit() {
    this.hasUpdateRequestInfoPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_REQUEST_UPDATE);
    this.hasUpdateDescriptionPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_DESCRIPTION_UPDATE);
    this.hasUpdateJustificationPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_JUSTIFICATION_UPDATE);
    this.hasUpdateClassificationPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_CLASSIFICATION_UPDATE);
    this.hasUpdateProgramPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_PROGRAM_UPDATE);
    this.hasUpdateAreaAffectedPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_AREA_AFFECTED_UPDATE);
    this.hasUpdateAdditionalPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ADDITIONAL_UPDATE);
    this.hasUpdateAuditPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_AUDIT_UPDATE);

    if (this.newRequirement) {
      this.loadClassificationData();
      this.loadProgramsData();
      this.getRealPropertyTags();
      this.areaCollapsed = true;
      this.validationCollapsed = true;
      this.disableIsFciIndicator = !this.requirement.isPackageInd;
      if (!this.requirement.typeRef) {
        this.requirement.typeRef = new RequirementTypeRef();
      }
      if (!this.requirement.codeRef) {
        this.requirement.codeRef = new RequirementCodeRef();
      }

      this.populateSelectedFacilitySystem(this.requirement);
      this.primaryFacilitySystemRequired = this.requirementsService.primaryFacilitySystemRequired(this.requirement);

      this.determineIsFciIndicator();
      this.toEditRequirement = this.requirement;
    } else {
      if (this.utilService.isNullOrEmpty(this.requirement.id)) {
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
      } else {
        this.editingDescriptionSubscription = this.requirementsService.editingDescriptionChanged$
          .pipe(takeUntil(this.destroy$))
          .subscribe((value) => {
            this.setEditing('description', value);
          });
        this.editingJustificationSubscription = this.requirementsService.editingJustificationChanged$
          .pipe(takeUntil(this.destroy$))
          .subscribe((value) => {
            this.setEditing('justification', value);
          });
      }
    }
    this.requirementCopy = this.requirement;
    this.determineIsFciIndicator();
  }

  private determineIsFciIndicator() {
    if (this.requirement.isPackageInd) {
      this.disableIsFciIndicator = true;
    } else {
      if (this.requirement.typeRef && this.requirement.requirementClass) {
        this.disableIsFciIndicator = !((this.requirement.typeRef.code === this.requirementsService.RECAPITALIZATION
          || this.requirement.typeRef.code === this.requirementsService.SUSTAINMENT)
          && this.requirement.requirementClass === RequirementClasses.CONDITION);
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  /*
    Because the description and justification use requirements-message-box-controls and all interactions with that
    component are handled through the requirementsService, we have to use the editing flags and methods in the
    requirements to set the local editing variables. We may want to reconsider the way the
    requirements-message-box-controls component is initialized.
  */

  public setEditing(component: string, value: boolean) {
    switch (component) {
      case 'request':
        this.editingRequest = value;
        break;
      case 'area':
        this.editingArea = value;
        break;
      case 'audit':
        this.editingAudit = value;
        break;
      case 'additional':
        this.editingAdditional = value;
        break;
      case 'customFieldValues':
        this.editingCustomFieldValues = value;
        break;
      case 'classification':
        this.editingClassification = value;
        break;
      case 'description':
        this.editingDescription = value;
        break;
      case 'justification':
        this.editingJustification = value;
        break;
      case 'program':
        this.editingProgram = value;
        break;
    }
    this.requirementsService.editingAnyComponent = value;
  }

  public cancelEditRequirementArea(): void {
    this.setEditing('area', false);
  }

  public cancelEditRequirementAudit(): void {
    this.setEditing('audit', false);
  }

  public cancelEditRequirementAdditional(): void {
    this.requirement = this.requirementCopy;
    this.setEditing('additional', false);
  }

  public cancelEditRequirementCustomFieldValues(): void {
    this.setEditing('customFieldValues', false);
  }

  public cancelEditRequirementClassification(): void {
    this.setEditing('classification', false);
  }

  public cancelEditRequirementDescription(): void {
    this.requirementsService.setEditing('description', false);
  }

  public cancelEditRequirementJustification(): void {
    this.requirementsService.setEditing('justification', false);
  }

  public cancelEditRequirementProgram(): void {
    this.setEditing('program', false);
  }

  public cancelEditRequirementRequestInfo(): void {
    this.setEditing('request', false);
  }

  public editRequirementArea() {
    this.getMeasurementUnits();
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    if (this.utilService.isStringNullOrEmpty(this.toEditRequirement.requirementAreaUom)) {
      this.toEditRequirement.requirementAreaUom = 'SF';
    }
    if (this.utilService.isStringNullOrEmpty(this.toEditRequirement.adequateAreaUom)) {
      this.toEditRequirement.adequateAreaUom = this.toEditRequirement.requirementAreaUom;
    }
    if (this.utilService.isStringNullOrEmpty(this.toEditRequirement.substandardAreaUom)) {
      this.toEditRequirement.substandardAreaUom = this.toEditRequirement.requirementAreaUom;
    }
    this.setEditing('area', true);
  }

  public editRequirementAudit() {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing('audit', true);
  }

  public editRequirementAdditional() {
    this.getRealPropertyTags();
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing('additional', true);
  }

  public editRequirementClassification() {
    this.loadClassificationData();
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    if (this.utilService.isObjectEmpty(this.toEditRequirement.typeRef)) {
      this.toEditRequirement.typeRef = new RequirementTypeRef();
    }
    if (this.utilService.isObjectEmpty(this.toEditRequirement.codeRef)) {
      this.toEditRequirement.codeRef = new RequirementCodeRef();
    }
    this.populateSelectedFacilitySystem(this.toEditRequirement);
    if (!this.utilService.isObjectEmpty(this.toEditRequirement.primarySubsystemRef)) {
      this.selectedFacilitySubsystem = {
        text: this.toEditRequirement.primarySubsystemRef.code + ' - ' + this.toEditRequirement.primarySubsystemRef.description,
        value: this.toEditRequirement.primarySubsystemRef.id
      };
    } else {
      this.selectedFacilitySubsystem = null;
    }
    this.requirementsService.isFciIndicator = this.toEditRequirement.isFciIndicator;
    this.primaryFacilitySystemRequired = this.requirementsService.primaryFacilitySystemRequired(this.toEditRequirement);
    this.setEditing('classification', true);
  }

  private populateSelectedFacilitySystem(requirement: Requirement) {
    if (!this.utilService.isObjectEmpty(requirement.primarySystemRef)) {
      this.selectedFacilitySystem = {
        text: requirement.primarySystemRef.code + ' - ' + requirement.primarySystemRef.description,
        value: requirement.primarySystemRef.id
      };
    } else {
      this.selectedFacilitySystem = null;
    }
  }

  public editRequirementDescription() {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.requirementsService.setEditing('description', true);
  }

  public editRequirementJustification() {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.requirementsService.setEditing('justification', true);
  }

  public editRequirementProgram() {
    this.loadProgramsData();
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.requirementsService.isFciIndicator = this.toEditRequirement.isFciIndicator;
    this.setEditing('program', true);

    // If requirement is part of project or package with a local project number, disable the local project number field
    this.disableLocalProjectNumber = !this.utilService.isNullOrEmpty(this.toEditRequirement.packageRefId) ||
      (!this.toEditRequirement.isPackageInd && this.toEditRequirement.projectRef &&
        this.toEditRequirement.projectRef.id &&
        !this.utilService.isNullOrEmpty(this.toEditRequirement.localProjectNumber));
  }

  public editRequirementRequestInfo() {
    this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    this.setEditing('request', true);
  }

  public getAllCustomFieldValues(): void {
    this.requirementsApiService.getAllCustomFieldValues(this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((getAllCustomFieldValuesResults: CustomFieldValue[]) => {
        this.customFieldValuesEdit = getAllCustomFieldValuesResults;
      });
  }

  public onConfirmSaveRequirementCustomFieldValues(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementCustomFieldValuesClicked.emit();
    } else {
      this.saveRequirementCustomFieldValues(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementCustomFieldValues(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      this.requirementsApiService.saveCustomFieldValues(this.requirement.id, this.customFieldValuesEdit)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.setEditing('customFieldValues', false); }))
        .subscribe((customFieldValueResults: CustomFieldValue[]) => {
          this.requirement.customFieldValues = customFieldValueResults;
          this.additionalChanges.emit(this.requirement);
          this.notificationService.successMsg('Custom Field Values saved');
        });
    } else {
      this.cancelEditRequirementCustomFieldValues();
    }
  }

  public getRequirementTypes() {
    if (this.utilService.isArrayNullOrEmpty(this.typeRefList)) {
      this.loadingTypeRefList = true;
      this.requirementsLookupApiService.getRequirementTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.typeRefList = result;
          this.typeRefOptionList = this.typeRefList.map(type => {
            return {
              text: type.code,
              value: type.id
            };
          });

          this.utilService.sortByName(this.typeRefOptionList, 'text');
          this.loadingTypeRefList = false;
        });
    }
  }

  public getRequirementClasses(): void {
    if (this.utilService.isArrayNullOrEmpty(this.classList)) {
      this.loadingClassList = true;
      this.requirementsLookupApiService.getRequirementClasses()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.classList = result;
          this.classList.sort();
          this.loadingClassList = false;
        });
    }
  }

  public getRequirementCodes() {
    if (this.utilService.isArrayNullOrEmpty(this.codeRefList)) {
      this.loadingCodeRefList = true;
      this.requirementsLookupApiService.getRequirementCodes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.codeRefList = result;
          this.codeRefOptionList = this.codeRefList.map(type => {
            return {
              text: type.code,
              value: type.id
            };
          });
          this.utilService.sortByName(this.codeRefOptionList, 'text');
          this.loadingCodeRefList = false;
        });
    }
  }

  public getRealPropertyTags(): void {
    this.loadingTagRefList = true;
    this.requirementsLookupApiService.getRealPropertyTags()
      .pipe(takeUntil(this.destroy$))
      .subscribe(tags => {
        this.tagRefList = tags;
        this.loadingTagRefList = false;
      });
  }

  public getRequirementPriorities() {
    if (this.utilService.isArrayNullOrEmpty(this.priorityList)) {
      this.loadingPriorityList = true;
      this.requirementsLookupApiService.getRequirementPriorities()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.priorityList = result;
          this.loadingPriorityList = false;
        });
    }
  }

  public getRequirementCriticalities(): void {
    if (this.utilService.isArrayNullOrEmpty(this.criticalityList)) {
      this.loadingCriticalityList = true;
      this.requirementsLookupApiService.getRequirementCriticalities()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.criticalityList = result;
          this.loadingCriticalityList = false;
        });
    }
  }

  public getRequirementHazardSeverities(): void {
    if (this.utilService.isArrayNullOrEmpty(this.hazardSeverityList)) {
      this.loadingHazardSeverityList = true;
      this.requirementsLookupApiService.getRequirementHazardSeverities()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.hazardSeverityList = result;
          this.loadingHazardSeverityList = false;
        });
    }
  }

  public getRequirementProbabilities() {
    if (this.utilService.isArrayNullOrEmpty(this.priorityList)) {
      this.loadingProbabilityRefList = true;
      this.requirementsLookupApiService.getRequirementProbabilities()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.probabilityRefList = result;
          this.loadingProbabilityRefList = false;
        });
    }
  }

  public getRequirementCategories() {
    if (this.utilService.isArrayNullOrEmpty(this.categoryRefList)) {
      this.loadingCategoryRefList = true;
      this.requirementsLookupApiService.getRequirementCategoryRefs()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.categoryRefList = result;
          this.loadingCategoryRefList = false;
        });
    }
  }

  public getRequirementWorkMethods() {
    if (this.utilService.isArrayNullOrEmpty(this.workMethodRefList)) {
      this.loadingWorkMethodsRefList = true;
      this.requirementsLookupApiService.getRequirementWorkMethods()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.workMethodRefList = result;
          this.loadingWorkMethodsRefList = false;
        });
    }
  }

  public getRequirementProgramTypes(): void {
    if (this.utilService.isArrayNullOrEmpty(this.programTypeList)) {
      this.loadingProgramTypeList = true;
      this.requirementsLookupApiService.getRequirementProgramTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.programTypeList = result.sort();
          this.loadingProgramTypeList = false;
        });
    }
  }

  public getRequirementProgramDesignStatus(): void {
    if (this.utilService.isArrayNullOrEmpty(this.programDesignStatusList)) {
      this.loadingProgramDesignStatus = true;
      this.requirementsLookupApiService.getRequirementProgramDesignStatus()
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.loadingProgramDesignStatus = false)
        )
        .subscribe(result => {
          this.programDesignStatusList = result;
          // Default to None
          if (!this.requirement.designStatus) {
            this.requirement.designStatus = 'None';
          }
        });
    }
  }

  public getRequirementSources() {
    if (this.utilService.isArrayNullOrEmpty(this.workMethodRefList)) {
      this.loadingRequirementSourcesList = true;
      this.requirementsLookupApiService.getRequirementSources()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.requirementSourcesList = result;
          this.loadingRequirementSourcesList = false;
        });
    }
  }

  public getMeasurementUnits() {
    if (this.utilService.isArrayNullOrEmpty(this.measurementUnits)) {
      this.loadingMeasurementUnits = true;
      this.realPropertyLookupApiService.getMeasurementUnits()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.measurementUnits = result;
          this.loadingMeasurementUnits = false;
        });
    }
  }

  public getFacilitySystems() {
    if (this.utilService.isArrayNullOrEmpty(this.facilitySystemList)) {
      this.loadingFacilitySystemList = true;
      this.requirementsLookupApiService.getFacilitySystemRefs()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.facilitySystemList = this.utilService.sortByName(result, 'code');
          this.facilitySystemOptionList = this.facilitySystemList.map(type => {
            return {
              text: type.code + ' - ' + type.description,
              value: type.id
            };
          });
          this.loadingFacilitySystemList = false;
        });
    }
  }

  public getFacilitySubsystems(facilitySystemCode: string) {
    this.loadingFacilitySubsystemList = true;
    this.requirementsLookupApiService.getFacilitySubsystemForFacilitySystem(facilitySystemCode)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.facilitySubsystemList = this.utilService.sortByName(result, 'code');
        this.facilitySubsystemOptionList = this.facilitySubsystemList.map(type => {
          return {
            text: type.code + ' - ' + type.description,
            value: type.id
          };
        });
        this.loadingFacilitySubsystemList = false;
      });
  }

  public loadClassificationData() {
    this.getRequirementTypes();
    this.getRequirementCodes();
    this.getRequirementPriorities();
    this.getRequirementCriticalities();
    this.getRequirementHazardSeverities();
    this.getRequirementProbabilities();
    this.getRequirementCategories();
    this.getRequirementWorkMethods();
    this.getRequirementClasses();
    this.getFacilitySystems();
    if (this.requirement && this.requirement.primarySystemRef && this.requirement.primarySystemRef.code) {
      this.getFacilitySubsystems(this.requirement.primarySystemRef.code);
    }
  }

  public loadProgramsData(): void {
    this.getRequirementProgramTypes();
    this.getRequirementSources();
    this.getRequirementProgramDesignStatus();
  }

  public openRequirementDescriptionBox() {
    if (this.editingDescription) {
      this.requirementsService.requirementBoxConfig.showOkCancelButtons = true;
      this.requirementsService.requirementBoxConfig.showCloseButton = false;
    }
    this.requirementsService.setRequirementDescriptionBoxOpen(true, this.toEditRequirement, this.destroy$);
  }

  public openRequirementJustificationBox() {
    if (this.editingJustification) {
      this.requirementsService.requirementBoxConfig.showOkCancelButtons = true;
      this.requirementsService.requirementBoxConfig.showCloseButton = false;
    }
    this.requirementsService.setRequirementJustificationBoxOpen(true, this.toEditRequirement, this.destroy$);
  }

  public onConfirmSaveRequirementArea(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementAreaClicked.emit();
    } else {
      this.saveRequirementArea(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementArea(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementAreaForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementAreaForm));
      } else {
        this.requirementsService.saveRequirementArea(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.setEditing('area', false);
          });
      }
    } else {
      this.cancelEditRequirementArea();
    }
  }

  public onConfirmSaveRequirementAudit(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementAuditClicked.emit();
    } else {
      this.saveRequirementAudit(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementAudit(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementAuditForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementAuditForm));
      } else {
        this.requirementsService.saveRequirementAudit(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.setEditing('audit', false);
          });
      }
    } else {
      this.cancelEditRequirementAudit();
    }
  }

  public onConfirmSaveRequirementAdditional(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementAdditionalClicked.emit();
    } else {
      this.saveRequirementAdditional(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementAdditional(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementAdditionalForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementAdditionalForm));
      } else {
        this.requirementsService.saveRequirementAdditional(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.setEditing('additional', false);
          });
      }
    } else {
      this.cancelEditRequirementAdditional();
    }
  }

  public onConfirmSaveRequirementClassification(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementClassificationClicked.emit();
    } else {
      this.saveRequirementClassification(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementClassification(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementClassificationForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementClassificationForm));
      } else {
        this.toEditRequirement.isFciIndicator = this.requirementsService.isFciIndicator;
        this.requirementsService.saveRequirementClassification(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.setEditing('classification', false);
          });
      }
    } else {
      this.cancelEditRequirementClassification();
    }
  }

  public onConfirmSaveRequirementDescription(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementDescriptionClicked.emit();
    } else {
      this.saveRequirementDescription(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementDescription(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementDescriptionForm.invalid) {
        this.notificationService.warningMsg('A description is required.');
      } else {
        this.requirementsService.saveRequirementDescription(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.requirementsService.setEditing('description', false);
          });
      }
    } else {
      this.cancelEditRequirementDescription();
    }
  }

  public onConfirmSaveRequirementJustification(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementJustificationClicked.emit();
    } else {
      this.saveRequirementJustification(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementJustification(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementJustificationForm.invalid) {
        this.notificationService.warningMsg('A justification is required.');
      } else {
        this.requirementsService.saveRequirementJustification(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.requirementsService.setEditing('justification', false);
          });
      }
    } else {
      this.cancelEditRequirementJustification();
    }
  }

  public onConfirmSaveRequirementProgram(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementProgramClicked.emit();
    } else {
      this.saveRequirementProgram(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementProgram(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementProgramForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementProgramForm));
      } else {
        this.toEditRequirement.isFciIndicator = this.requirementsService.isFciIndicator;
        this.requirementsService.saveRequirementProgram(this.toEditRequirement)
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.setEditing('program', false))
          )
          .subscribe(requirement => {
            if (this.requirement.localProjectNumber !== requirement.localProjectNumber
              || this.requirement.programFiscalYear !== requirement.programFiscalYear) {
              this.requirementsService.refreshRequirementManagement$.next(true);
            }
            this.additionalChanges.emit(requirement);
          });
      }
    } else {
      this.cancelEditRequirementProgram();
    }
  }

  public onConfirmSaveRequirementRequest(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveRequirementRequestClicked.emit();
    } else {
      this.saveRequirementRequest(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementRequest(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementRequestForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementRequestForm));
      } else {
        this.requirementsService.saveRequirementRequest(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.additionalChanges.emit(requirement);
            this.setEditing('request', false);
          });
      }
    } else {
      this.cancelEditRequirementRequestInfo();
    }
  }

  public requirementAreaUomChanged(): void {
    if (!this.utilService.isStringNullOrEmpty(this.toEditRequirement.requirementAreaUom)) {
      this.toEditRequirement.adequateAreaUom = this.toEditRequirement.requirementAreaUom;
      this.toEditRequirement.substandardAreaUom = this.toEditRequirement.requirementAreaUom;
    }
  }

  public requirementTypeChanged(typeId: string): void {
    const typeRef: RequirementTypeRef = this.typeRefList.find(type => type.id === typeId);
    if (typeRef) {
      this.toEditRequirement.typeRef = new RequirementTypeRef(typeRef);
    }
    this.evaluateIsFciIndicator();
    this.primaryFacilitySystemRequired = this.requirementsService.primaryFacilitySystemRequired(this.toEditRequirement);

    if (!this.toEditRequirement.typeRef) {
      this.toEditRequirement.typeRef = new RequirementTypeRef();
    }
  }

  public requirementCodeChanged(codeId: string): void {
    const codeRef: RequirementCodeRef = this.codeRefList.find(code => code.id === codeId);
    if (codeRef) {
      this.toEditRequirement.codeRef = new RequirementCodeRef(codeRef);
    }
  }

  public requirementClassChanged(): void {
    this.evaluateIsFciIndicator();
    this.primaryFacilitySystemRequired = this.requirementsService.primaryFacilitySystemRequired(this.toEditRequirement);
  }

  private evaluateIsFciIndicator(): void {
    if (!this.toEditRequirement.isPackageInd) {
      if (this.toEditRequirement.typeRef && this.toEditRequirement.requirementClass) {
        if ((this.toEditRequirement.typeRef.code === this.requirementsService.RECAPITALIZATION
          || this.toEditRequirement.typeRef.code === this.requirementsService.SUSTAINMENT)
          && this.toEditRequirement.requirementClass === RequirementClasses.CONDITION) {
          this.requirementsService.isFciIndicator = true;
          this.disableIsFciIndicator = false;
        } else {
          this.requirementsService.isFciIndicator = false;
          this.disableIsFciIndicator = true;
        }
      }
    }
  }

  public onIsFciIndicatorChanged(): void {
    if (!this.requirement.isPackageInd && !this.requirementsService.isFciIndicator) {
      this.requirementsService.confirmationMessage = 'If the FCI indicator is unchecked, ' +
        'the work estimate from this requirement will not be included in the FCI/Q-Rating calculation for this Facility.' +
        ' Do you want to continue?';
      this.requirementsService.setIsFciIndicatorBoxOpen(true);
    }
  }

  public facilitySystemChanged(): void {
    if (this.selectedFacilitySystem) {
      this.toEditRequirement.primarySystemRef
        = this.facilitySystemList.find(facilitySystem => facilitySystem.id === this.selectedFacilitySystem.value);
      this.getFacilitySubsystems(this.toEditRequirement.primarySystemRef.code);
      this.selectedFacilitySubsystem = null;
      this.toEditRequirement.primarySubsystemRef = null;
    } else {
      this.toEditRequirement.primarySystemRef = null;
      this.toEditRequirement.primarySubsystemRef = null;
    }
  }

  public facilitySubsystemChanged(): void {
    if (this.selectedFacilitySubsystem) {
      this.toEditRequirement.primarySubsystemRef
        = this.facilitySubsystemList.find(facilitySubsystem => facilitySubsystem.id === this.selectedFacilitySubsystem.value);
    } else {
      this.toEditRequirement.primarySubsystemRef = null;
    }
  }
}
