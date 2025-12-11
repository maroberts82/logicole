import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {RequirementsService} from '../../../services/requirements.service';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Subject, Subscription} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ButtonTypeEnum} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {Requirement} from '../../models/requirement.model';

@Component({
  selector: 'lc-requirement-analysis',
  templateUrl: './requirement-analysis.component.html'
})
export class RequirementAnalysisComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public newRequirement: boolean = false;
  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean;


  @Output() public saveImpactNotProvidedClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveCurrentSituationClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveEconomicAnalysisClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveRequirementExplanationClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveHazmatInfoClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveProjectExplanationClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public savePhasingSummaryClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public saveOtherProposedProjectsClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public analysisChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public editingImpactNotProvided: boolean = false;
  public editingCurrentSituation: boolean = false;
  public editingRequirementExplanation: boolean = false;
  public editingHazmatInfo: boolean = false;
  public editingProjectExplanation: boolean = false;
  public editingEconomicAnalysis: boolean = false;
  public editingPhasingSummary: boolean = false;
  public editingOtherProposedProjects: boolean = false;

  public impactNotProvidedCollapsed: boolean = false;
  public currentSituationCollapsed: boolean = false;
  public requirementExplanationCollapsed: boolean = false;
  public hazmatInfoCollapsed: boolean = false;
  public projectExplanationCollapsed: boolean = false;
  public economicAnalysisCollapsed: boolean = false;
  public phasingSummaryCollapsed: boolean = false;
  public otherProposedProjectsCollapsed: boolean = false;
  public hasUpdateAnalysisPermission: boolean;
  public toEditRequirement: Requirement;

  private editingImpactNotProvidedSubscription: Subscription;
  private editingCurrentSituationSubscription: Subscription;
  private editingRequirementExplanationSubscription: Subscription;
  private editingHazmatInfoSubscription: Subscription;
  private editingProjectExplanationSubscription: Subscription;
  private editingEconomicAnalysisSubscription: Subscription;
  private editingPhasingSummarySubscription: Subscription;
  private editingOtherProposedProjectsSubscription: Subscription;

  @ViewChild('requirementImpactNotProvidedForm') public requirementImpactNotProvidedForm: NgForm;
  @ViewChild('requirementCurrentSituationForm') public requirementCurrentSituationForm: NgForm;
  @ViewChild('requirementRequirementExplanationForm') public requirementRequirementExplanationForm: NgForm;
  @ViewChild('requirementHazmatInfoForm') public requirementHazmatInfoForm: NgForm;
  @ViewChild('requirementProjectExplanationForm') public requirementProjectExplanationForm: NgForm;
  @ViewChild('requirementEconomicAnalysisForm') public requirementEconomicAnalysisForm: NgForm;
  @ViewChild('requirementPhasingSummaryForm') public requirementPhasingSummaryForm: NgForm;
  @ViewChild('requirementOtherProposedProjectsForm') public requirementOtherProposedProjectsForm: NgForm;

  constructor(public requirementsService: RequirementsService,
              public utilService: UtilService,
              public permissionService: PermissionService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      this.toEditRequirement = new Requirement(changes.requirement.currentValue);
    }
  }

  public ngOnInit() {
    this.hasUpdateAnalysisPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ANALYSIS_UPDATE);
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    } else {
      this.editingImpactNotProvidedSubscription = this.requirementsService.editingImpactNotProvidedChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('impactNotProvided', value);
        });
      this.editingCurrentSituationSubscription = this.requirementsService.editingCurrentSituationChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('currentSituation', value);
        });
      this.editingRequirementExplanationSubscription = this.requirementsService.editingRequirementExplanationChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('requirementExplanation', value);
        });
      this.editingHazmatInfoSubscription = this.requirementsService.editingHazmatInfoChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('hazmatInfo', value);
        });
      this.editingProjectExplanationSubscription = this.requirementsService.editingProjectExplanationChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('projectExplanation', value);
        });
      this.editingEconomicAnalysisSubscription = this.requirementsService.editingEconomicAnalysisChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('economicAnalysis', value);
        });
      this.editingPhasingSummarySubscription = this.requirementsService.editingPhasingSummaryChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('phasingSummary', value);
        });
      this.editingOtherProposedProjectsSubscription = this.requirementsService.editingOtherProposedProjectsChanged$
        .pipe(takeUntil(this.destroy$))
        .subscribe((value) => {
          this.setEditing('otherProposedProjects', value);
        });

      this.toEditRequirement = this.utilService.deepCopy(this.requirement);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(component: string, value: boolean) {
    switch (component) {
      case 'impactNotProvided':
        this.editingImpactNotProvided = value;
        break;
      case 'currentSituation':
        this.editingCurrentSituation = value;
        break;
      case 'requirementExplanation':
        this.editingRequirementExplanation = value;
        break;
      case 'hazmatInfo':
        this.editingHazmatInfo = value;
        break;
      case 'projectExplanation':
        this.editingProjectExplanation = value;
        break;
      case 'economicAnalysis':
        this.editingEconomicAnalysis = value;
        break;
      case 'phasingSummary':
        this.editingPhasingSummary = value;
        break;
      case 'otherProposedProjects':
        this.editingOtherProposedProjects = value;
        break;
    }
    this.requirementsService.editingAnyComponent = value;
  }

  public editImpactNotProvided() {
    this.requirementsService.setEditing('impactNotProvided', true);
    this.impactNotProvidedCollapsed = false;
  }

  public editCurrentSituation() {
    this.requirementsService.setEditing('currentSituation', true);
    this.currentSituationCollapsed = false;
  }

  public editRequirementExplanation() {
    this.requirementsService.setEditing('requirementExplanation', true);
    this.requirementExplanationCollapsed = false;
  }

  public editHazmatInfo() {
    this.requirementsService.setEditing('hazmatInfo', true);
    this.hazmatInfoCollapsed = false;
  }

  public editProjectExplanation() {
    this.requirementsService.setEditing('projectExplanation', true);
    this.projectExplanationCollapsed = false;
  }

  public editEconomicAnalysis() {
    this.requirementsService.setEditing('economicAnalysis', true);
    this.economicAnalysisCollapsed = false;
  }

  public editPhasingSummary() {
    this.requirementsService.setEditing('phasingSummary', true);
    this.phasingSummaryCollapsed = false;
  }

  public editOtherProposedProjects() {
    this.requirementsService.setEditing('otherProposedProjects', true);
    this.otherProposedProjectsCollapsed = false;
  }

  public openRequirementAnalysisBox(label: string, text: string) {
    this.requirementsService.analysisText = text;
    this.requirementsService.analysisTitle = label;

    if (this.requirementsService.analysisTitle === this.requirementsService.editingAnalysisTitle) {
      this.requirementsService.requirementBoxConfig.showOkCancelButtons = true;
      this.requirementsService.requirementBoxConfig.showCloseButton = false;
    }
    this.requirementsService.setRequirementAnalysisBoxOpen(this.toEditRequirement, true, this.destroy$);
  }

  public onConfirmSaveImpactNotProvided(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveImpactNotProvidedClicked.emit();
    } else {
      this.saveRequirementImpactNotProvided(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementImpactNotProvided(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementImpactNotProvidedForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveImpactNotProvided(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('impactNotProvided', false);
          });
      }
    } else {
      this.requirementsService.setEditing('impactNotProvided', false);
    }
  }

  public onConfirmSaveCurrentSituation(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveCurrentSituationClicked.emit();
    } else {
      this.saveRequirementCurrentSituation(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementCurrentSituation(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementCurrentSituationForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveCurrentSituation(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('currentSituation', false);
          });
      }
    } else {
      this.requirementsService.setEditing('currentSituation', false);
    }
  }

  public onConfirmSaveRequirementExplanation(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveRequirementExplanationClicked.emit();
    } else {
      this.saveRequirementExplanation(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementExplanation(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementRequirementExplanationForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveRequirementExplanation(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('requirementExplanation', false);
          });
      }
    } else {
      this.requirementsService.setEditing('requirementExplanation', false);
    }
  }

  public onConfirmSaveHazmatInfo(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveHazmatInfoClicked.emit();
    } else {
      this.saveRequirementHazmatInfo(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementHazmatInfo(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementHazmatInfoForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveHazmatInfo(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('hazmatInfo', false);
          });
      }
    } else {
      this.requirementsService.setEditing('hazmatInfo', false);
    }
  }

  public onConfirmSaveProjectExplanation(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveProjectExplanationClicked.emit();
    } else {
      this.saveRequirementProjectExplanation(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementProjectExplanation(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementProjectExplanationForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveProjectExplanation(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('projectExplanation', false);
          });
      }
    } else {
      this.requirementsService.setEditing('projectExplanation', false);
    }
  }

  public onConfirmSaveEconomicAnalysis(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveEconomicAnalysisClicked.emit();
    } else {
      this.saveRequirementEconomicAnalysis(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementEconomicAnalysis(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementEconomicAnalysisForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveEconomicAnalysis(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('economicAnalysis', false);
          });
      }
    } else {
      this.requirementsService.setEditing('economicAnalysis', false);
    }
  }

  public onConfirmSavePhasingSummary(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.savePhasingSummaryClicked.emit();
    } else {
      this.saveRequirementPhasingSummary(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementPhasingSummary(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementPhasingSummaryForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.savePhasingSummary(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('phasingSummary', false);
          });
      }
    } else {
      this.requirementsService.setEditing('phasingSummary', false);
    }
  }

  public onConfirmSaveOtherProposedProjects(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.toEditRequirement)) {
      this.saveOtherProposedProjectsClicked.emit();
    } else {
      this.saveRequirementOtherProposedProjects(ButtonTypeEnum.OK);
    }
  }

  public saveRequirementOtherProposedProjects(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.requirementOtherProposedProjectsForm.invalid) {
        this.notificationService.warningMsg('The field is invalid');
      } else {
        this.requirementsService.saveOtherProposedProjects(this.toEditRequirement)
          .pipe(takeUntil(this.destroy$))
          .subscribe(requirement => {
            this.analysisChanges.next(requirement);
            this.requirementsService.setEditing('otherProposedProjects', false);
          });
      }
    } else {
      this.requirementsService.setEditing('otherProposedProjects', false);
    }
  }
}
