import {Injectable} from '@angular/core';
import {RequirementsApiService} from './requirements-api.service';
import {Requirement} from '../requirements/models/requirement.model';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {BehaviorSubject, Observable, of, Subject} from 'rxjs';
import {RequirementHeader} from '../requirements/models/requirement-header.model';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';
import {RequirementRequest} from '../requirements/models/requirement-request.model';
import {Attachment, MessageBoxConfiguration} from '@lc-app-models';
import {RequirementDescription} from '../requirements/models/requirement-description.model';
import {UtilService} from '../../../services/util.service';
import {RequirementJustification} from '../requirements/models/requirement-justification.model';
import {RequirementLookupApiService} from './requirements-lookup-api.service';
import {RequirementClassification} from '../requirements/models/requirement-classification.model';
import {RequirementProgram} from '../requirements/models/requirement-program.model';
import {RequirementArea} from '../requirements/models/requirement-area.model';
import {RequirementAudit} from '../requirements/models/requirement-audit.model';
import {SpaceRef} from '../space/models/space-ref.model';
import {RequirementEstimateHeader} from '../requirements/models/requirement-estimate-header.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {RequirementRef} from '../requirements/models/requirement-ref.model';
import {takeUntil, tap} from 'rxjs/operators';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {NotificationService} from '@lc-services/*';
import {ZoneRef} from '../space/models/zone-ref.model';
import {RequirementValidation} from '../requirements/models/requirement-validation.model';
import {Project} from '../project/models/project.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {FacilityRef} from '../models/facility-ref.model';
import {RequirementAdditional} from '../requirements/models/requirement-additional.model';
import {Journal} from '../../../models/journal.model';
import {RequirementEstimateCost} from '../requirements/models/requirement-estimate-cost.model';
import {SectionRef} from '../section/models/section-ref.model';
import {RequirementReview} from '../requirements/models/requirement-workflow/requirement-review';
import {RequirementPrioritizationAction} from '../requirements/models/requirement-prioritization-action.model';
import {RequirementPackage} from '../requirements/models/requirement-package.model';
import {DaForm4283Form} from '../requirements/models/da-form-4283-form.model';
import {DdForm1391Form} from '../requirements/models/dd-form-1391-form.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {RealPropertyProjectFund} from '../models/real-property-project-fund.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {RealPropertyFundingNodeSummary} from '../models/real-property-funding-node-summary.model';
import {RequirementClasses} from '../requirements/models/requirement-classes.enum';

@Injectable({
    providedIn: 'root'
  }
)

export class RequirementsService {
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';

  public ANALYSIS_CURRENT_SITUATION = 'Current Situation';
  public ANALYSIS_IMPACT_NOT_PROVIDED = 'Impact if not provided';
  public ANALYSIS_HAZMAT_INFO = 'Hazardous Material Information';
  public ANALYSIS_ECONOMIC_ANALYSIS = 'Economic Analysis';
  public ANALYSIS_PHASING_SUMMARY = 'Phasing Summary';
  public ANALYSIS_PROJECT_EXPLANATION = 'Project Explanation';
  public ANALYSIS_REQUIREMENT_EXPLANATION = 'Requirement Explanation';
  public ANALYSIS_OTHER_PROPOSED_PROJECTS = 'Other Proposed Projects';

  public readonly RECAPITALIZATION: string = 'Recapitalization';
  public readonly SUSTAINMENT: string = 'Sustainment';

  public analysisTitle: string;
  public analysisText: string;
  public isFciIndicator: boolean = false;

  public editingAnyComponent: boolean = false;
  public editingAnalysisTitle: string = '';
  public editingDescriptionChanged$: Subject<boolean> = new Subject<boolean>();
  public editingJustificationChanged$: Subject<boolean> = new Subject<boolean>();
  public editingImpactNotProvidedChanged$: Subject<boolean> = new Subject<boolean>();
  public editingCurrentSituationChanged$: Subject<boolean> = new Subject<boolean>();
  public editingEconomicAnalysisChanged$: Subject<boolean> = new Subject<boolean>();
  public editingRequirementExplanationChanged$: Subject<boolean> = new Subject<boolean>();
  public editingHazmatInfoChanged$: Subject<boolean> = new Subject<boolean>();
  public editingProjectExplanationChanged$: Subject<boolean> = new Subject<boolean>();
  public editingPhasingSummaryChanged$: Subject<boolean> = new Subject<boolean>();
  public editingOtherProposedProjectsChanged$: Subject<boolean> = new Subject<boolean>();
  public editingEstimateCostChanged$: Subject<boolean> = new Subject<boolean>();

  public confirmationMessage: string;

  public areRequirementSummariesLoading: boolean = false;
  public allRequirementSummariesList: Array<RequirementSummary> = [];

  public requirementSelections: RequirementSummary[] = [];
  public associatedRequirementsForPackage: Requirement[] = [];
  public requirementRefListToSend: RequirementRef[] = [];
  public associatedFacilityRefs: FacilityRef[] = [];
  public readonlySelectedRequirement: boolean = false;

  public totalCost: number = 0;

  public selectedReview: RequirementReview;

  public requirementBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public confirmDeletePackageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public confirmCreateProjectBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public confirmCreateWorkOrderBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public isFciIndicatorBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  private openRequirementJustificationBox$: Subject<{isOpen: boolean, requirement: Requirement}> = new Subject<{isOpen: boolean, requirement: Requirement}>();
  private openRequirementDescriptionBox$: Subject<{isOpen: boolean, requirement: Requirement}> = new Subject<{isOpen: boolean, requirement: Requirement}>();
  private openRequirementBox$: Subject<boolean> = new Subject<boolean>();
  private openConfirmDeletePackageBox$: Subject<boolean> = new Subject<boolean>();
  private openConfirmCreateProjectBox$: Subject<boolean> = new Subject<boolean>();
  private openConfirmCreateWorkOrderBox$: Subject<boolean> = new Subject<boolean>();
  private openIsFciIndicatorBox$: Subject<boolean> = new Subject<boolean>();
  public refreshRequirementManagement$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRequirementWorkflow$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshJournalActionStats$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRequestActionStats$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public currentRequirementChanged$: Subject<Requirement> = new Subject<Requirement>();

  constructor(public requirementsApiService: RequirementsApiService,
              private requirementsLookupApiService: RequirementLookupApiService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public setEditing(component: string, value: boolean) {
    let _editingAnalysisTitle: string = '';
    switch (component) {
      case 'description':
        this.editingDescriptionChanged$.next(value);
        break;
      case 'justification':
        this.editingJustificationChanged$.next(value);
        break;
      case 'impactNotProvided':
        _editingAnalysisTitle = value ? this.ANALYSIS_IMPACT_NOT_PROVIDED : '';
        this.editingImpactNotProvidedChanged$.next(value);
        break;
      case 'currentSituation':
        _editingAnalysisTitle = value ? this.ANALYSIS_CURRENT_SITUATION : '';
        this.editingCurrentSituationChanged$.next(value);
        break;
      case 'economicAnalysis':
        _editingAnalysisTitle = value ? this.ANALYSIS_ECONOMIC_ANALYSIS : '';
        this.editingEconomicAnalysisChanged$.next(value);
        break;
      case 'requirementExplanation':
        _editingAnalysisTitle = value ? this.ANALYSIS_REQUIREMENT_EXPLANATION : '';
        this.editingRequirementExplanationChanged$.next(value);
        break;
      case 'hazmatInfo':
        _editingAnalysisTitle = value ? this.ANALYSIS_HAZMAT_INFO : '';
        this.editingHazmatInfoChanged$.next(value);
        break;
      case 'projectExplanation':
        _editingAnalysisTitle = value ? this.ANALYSIS_PROJECT_EXPLANATION : '';
        this.editingProjectExplanationChanged$.next(value);
        break;
      case 'phasingSummary':
        _editingAnalysisTitle = value ? this.ANALYSIS_PHASING_SUMMARY : '';
        this.editingPhasingSummaryChanged$.next(value);
        break;
      case 'otherProposedProjects':
        _editingAnalysisTitle = value ? this.ANALYSIS_OTHER_PROPOSED_PROJECTS : '';
        this.editingOtherProposedProjectsChanged$.next(value);
        break;
      case 'estimateCost':
        this.editingEstimateCostChanged$.next(value);
        break;
    }
    this.editingAnalysisTitle = _editingAnalysisTitle;
  }

  public primaryFacilitySystemRequired(requirement: Requirement): boolean {
    return (requirement.typeRef.code === this.RECAPITALIZATION && requirement.requirementClass === RequirementClasses.CONDITION);
  }

  public getRequirementsSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[], searchRoomId: string) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;

    if (searchRoomId) {
      return this.requirementsApiService.getRequirementsSearchResultsAndAggregationsByRoomId(searchRoomId, searchInput);
    } else {
      return this.requirementsApiService.getRequirementsSearchResultsAndAggregations(searchInput);
    }
  }

  public goToRequirementDetails(requirementId: string, reload?: boolean) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {
      'id': requirementId
    }, reload);
    window.scrollTo(0, 0);
  }

  public getRequirementById(requirementId: string): Observable<Requirement> {
    return this.requirementsApiService.getRequirementById(requirementId);
  }

  public getRequirementSummaryById(requirementId: string): Observable<RequirementSummary> {
    return this.requirementsApiService.getRequirementSummaryById(requirementId);
  }

  public getProgramFiscalYears(): Observable<string[]> {
    return this.requirementsApiService.getProgramFiscalYears();
  }

  public getUnfundedRequirements(fiscalYear: string): Observable<RequirementPrioritizationAction> {
    return this.requirementsApiService.getUnfundedRequirements(fiscalYear);
  }

  public saveRequirementPrioritization(requirementPrioritization: RequirementPrioritizationAction): Observable<RequirementPrioritizationAction>{
    return this.requirementsApiService.saveRequirementPrioritization(requirementPrioritization);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return this.requirementsApiService.getAssetsByIds(assetList);
  }

  public getMaxRequirementAttachmentSize() {
    return this.requirementsApiService.getMaxRequirementAttachmentSize();
  }

  public getRequirementPackagesByPackageId(requirementId: string): Observable<RequirementPackage[]>{
    return this.requirementsApiService.getRequirementPackagesByPackageId(requirementId);
  }

  public getAvailableRequirementsToPackage(requirementId: string) {
    return this.requirementsApiService.getAvailableRequirementsToPackage(requirementId);
  }

  public isRequirementDescriptionBoxOpen(): Observable<{isOpen: boolean, requirement: Requirement}> {
    return this.openRequirementDescriptionBox$.asObservable();
  }

  public isRequirementJustificationBoxOpen(): Observable<{isOpen: boolean, requirement: Requirement}> {
    return this.openRequirementJustificationBox$.asObservable();
  }

  public getRequirementsList(requirementSelections?: RequirementSummary[]): Observable<Requirement[]> {
    const selections = requirementSelections ? requirementSelections : this.requirementSelections;
    return this.requirementsApiService.getRequirementsList(selections);
  }

  public getRequirementSummariesByEquipmentId(equipmentId: string): Observable<RequirementSummary[]> {
    return this.requirementsApiService.getRequirementSummariesByEquipmentId(equipmentId);
  }

  public getRequirementSummariesByRoomId(roomId: string): Observable<RequirementSummary[]> {
    return this.requirementsApiService.getRequirementSummariesByRoomId(roomId);
  }

  public generateDaForm4283Form(requirementIds: string[]): Observable<DaForm4283Form[]> {
    return this.requirementsApiService.generateDaForm4283Form(requirementIds);
  }

  public generateDdForm1391Form(requirementIds: string[]): Observable<DdForm1391Form[]> {
    return this.requirementsApiService.generateDdForm1391Form(requirementIds);
  }

  public isConfirmDeletePackageBoxOpen(): Observable<boolean> {
    return this.openConfirmDeletePackageBox$.asObservable();
  }

  public isConfirmCreateProjectBoxOpen(): Observable<boolean> {
    return this.openConfirmCreateProjectBox$.asObservable();
  }

  public isConfirmCreateWorkOrderBoxOpen(): Observable<boolean> {
    return this.openConfirmCreateWorkOrderBox$.asObservable();
  }

  public isRequirementAnalysisBoxOpen(): Observable<boolean> {
    return this.openRequirementBox$.asObservable();
  }

  public isFciIndicatorBoxOpen(): Observable<boolean> {
    return this.openIsFciIndicatorBox$.asObservable();
  }

  public removeRequirementAttachment(requirement: Requirement, fileId: string) {
    return this.requirementsApiService.removeRequirementAttachment(requirement.id, fileId);
  }

  public setRequirementDescriptionBoxOpen(isOpen: boolean, requirement: Requirement, destroy$: Subject<boolean>, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'OK' :
            this.saveRequirementDescription(requirement)
              .pipe(takeUntil(destroy$))
              .subscribe( result => {
                this.setEditing('description', false);
                this.currentRequirementChanged$.next(result);
              });
            break;
          case 'Cancel' :
            this.setEditing('description', false);
            break;
        }
      }
      this.requirementBoxConfig.showOkCancelButtons = false;
      this.requirementBoxConfig.showCloseButton = true;
    }
    this.openRequirementDescriptionBox$.next({isOpen, requirement});
  }

  public setRequirementJustificationBoxOpen(isOpen: boolean, requirement: Requirement, destroy$: Subject<boolean>, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'OK' :
            this.saveRequirementJustification(requirement)
              .pipe(takeUntil(destroy$))
              .subscribe( result => {
                this.setEditing('justification', false);
                this.currentRequirementChanged$.next(result);
              });
            break;
          case 'Cancel' :
            this.setEditing('justification', false);
            break;
        }
      }
      this.requirementBoxConfig.showOkCancelButtons = false;
      this.requirementBoxConfig.showCloseButton = true;
    }
    this.openRequirementJustificationBox$.next({isOpen, requirement});
  }

  public setConfirmDeletePackageBoxOpen(requirement: Requirement, isOpen: boolean, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.deletePackage(requirement);
            break;
          case 'No' :
            break;
        }
      }
    }
    this.openConfirmDeletePackageBox$.next(isOpen);
  }

  public setConfirmCreateProjectBoxOpen(requirement: Requirement, isOpen: boolean, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.createProjectFromRequirement(requirement);
            break;
          case 'No' :
            break;
        }
      }
    }
    this.openConfirmCreateProjectBox$.next(isOpen);
  }

  public setConfirmCreateWorkOrderBoxOpen(requirement: Requirement, isOpen: boolean, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.createWorkOrderFromRequirement(requirement);
            break;
          case 'No' :
            break;
        }
      }
    }
    this.openConfirmCreateWorkOrderBox$.next(isOpen);
  }

  public setIsFciIndicatorBoxOpen(isOpen: boolean, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.isFciIndicator = false;
            break;
          case 'No' :
            this.isFciIndicator = true;
            break;
        }
      }
    }
    this.openIsFciIndicatorBox$.next(isOpen);
  }

  public saveEstimateDetails(requirement: Requirement): Observable<Requirement> {
    const req: RequirementEstimateHeader = new RequirementEstimateHeader();
    req.id = requirement.id;
    req.equipmentCostAmt = requirement.equipmentCostAmt;
    req.estimateDate = requirement.estimateDate;
    req.estimateDesignAmt = requirement.estimateDesignAmt;
    req.estimateSource = requirement.estimateSource;
    req.estimateSourceType = !this.utilService.isNullOrEmpty(requirement.estimateSourceType) ? requirement.estimateSourceType : null;
    req.estimateWorkAmt = requirement.estimateWorkAmt;
    req.estimatorName = requirement.estimatorName;
    req.estimatorPhone = requirement.estimatorPhone;
    req.estimatorEmail = requirement.estimatorEmail;
    req.temporaryFacilityCostAmt = requirement.temporaryFacilityCostAmt;
    req.fundingSourceRef = requirement.fundingSourceRef;
    req.executionMethodRef = requirement.executionMethodRef;
    req.isIncludeOverheadInd = requirement.isIncludeOverheadInd;
    req.estimateAdjustmentFactor = requirement.estimateAdjustmentFactor;

    return this.requirementsApiService.saveRequirementEstimateHeader(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Estimate details saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Estimate details could not be saved.');
      })
    );
  }

  public saveEstimateList(requirement: Requirement): Observable<Requirement> {
    const req: RequirementEstimateCost = new RequirementEstimateCost();
    requirement.estimateList.map(item => {
      item.itemTotal = item.itemCost * item.itemQuantity;
    });
    req.estimateList = requirement.estimateList;
    req.estimateWorkAmt = requirement.estimateWorkAmt;
    req.id = requirement.id;

    return this.requirementsApiService.saveRequirementEstimateList(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Estimate cost saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Estimate cost could not be saved.');
      })
    );
  }

  public saveEstimateOverhead(requirement: Requirement): Observable<Requirement> {
    if (this.utilService.isArrayNullOrEmpty(requirement.overheadList)) {
      requirement.overheadList = [];
    }
    return this.requirementsApiService.saveRequirementOverhead(requirement.id, requirement.overheadList)
      .pipe(
        tap(_ => {
          this.notificationService.successMsg('Estimate overhead saved successfully.');
        }, _ => {
          this.notificationService.errorMsg('Estimate overhead could not be saved.');
        })
      );
  }

  public saveEstimateValidation(requirement: Requirement): Observable<Requirement> {
    const req: RequirementValidation = new RequirementValidation();
    req.validationDate = requirement.validationDate;
    req.validationSource = requirement.validationSource;

    return this.requirementsApiService.saveRequirementValidation(requirement.id, req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Estimate validation saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Estimate validation could not be saved.');
      })
    );
  }

  public setRequirementAnalysisBoxOpen(requirement: Requirement, isOpen: boolean, destroy$: Subject<boolean>, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'OK' :
            switch (this.analysisTitle) {
              case this.ANALYSIS_IMPACT_NOT_PROVIDED :
                requirement.impactNotProvided = this.analysisText;
                this.saveImpactNotProvided(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('impactNotProvided', false);
                  });
                break;
              case this.ANALYSIS_CURRENT_SITUATION :
                requirement.currentSituation = this.analysisText;
                this.saveCurrentSituation(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('currentSituation', false);
                  });
                break;
              case this.ANALYSIS_REQUIREMENT_EXPLANATION :
                requirement.requirementExplanation = this.analysisText;
                this.saveRequirementExplanation(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('requirementExplanation', false);
                  });
                break;
              case this.ANALYSIS_HAZMAT_INFO :
                requirement.hazmatInfo = this.analysisText;
                this.saveHazmatInfo(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('hazmatInfo', false);
                  });
                break;
              case this.ANALYSIS_PROJECT_EXPLANATION :
                requirement.projectExplanation = this.analysisText;
                this.saveProjectExplanation(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('projectExplanation', false);
                  });
                break;
              case this.ANALYSIS_ECONOMIC_ANALYSIS :
                requirement.economicAnalysis = this.analysisText;
                this.saveEconomicAnalysis(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('economicAnalysis', false);
                  });
                break;
              case this.ANALYSIS_PHASING_SUMMARY :
                requirement.phasingSummary = this.analysisText;
                this.savePhasingSummary(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('phasingSummary', false);
                  });
                break;
              case this.ANALYSIS_OTHER_PROPOSED_PROJECTS :
                requirement.otherProposedProjects = this.analysisText;
                this.saveOtherProposedProjects(requirement)
                  .pipe(takeUntil(destroy$))
                  .subscribe( _ => {
                    this.setEditing('otherProposedProjects', false);
                  });
                break;
            }
            break;
          case 'Cancel' :
            switch (this.analysisTitle) {
              case this.ANALYSIS_IMPACT_NOT_PROVIDED: this.setEditing('impactNotProvided', false); break;
              case this.ANALYSIS_CURRENT_SITUATION: this.setEditing('currentSituation', false); break;
              case this.ANALYSIS_REQUIREMENT_EXPLANATION: this.setEditing('requirementExplanation', false); break;
              case this.ANALYSIS_HAZMAT_INFO: this.setEditing('hazmatInfo', false); break;
              case this.ANALYSIS_PROJECT_EXPLANATION: this.setEditing('projectExplanation', false); break;
              case this.ANALYSIS_ECONOMIC_ANALYSIS: this.setEditing('economicAnalysis', false); break;
              case this.ANALYSIS_PHASING_SUMMARY: this.setEditing('phasingSummary', false); break;
              case this.ANALYSIS_OTHER_PROPOSED_PROJECTS: this.setEditing('otherProposedProjects', false); break;
            }
            break;
        }
      }
      this.requirementBoxConfig.showOkCancelButtons = false;
      this.requirementBoxConfig.showCloseButton = true;
    }
    this.openRequirementBox$.next(isOpen);
  }

  public saveCurrentSituation(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.saveCurrentSituation(requirement.id, requirement.currentSituation).pipe(
      tap(_ => {
        this.notificationService.successMsg('Current situation saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Current situation could not be saved.');
      })
    );
  }

  public saveEconomicAnalysis(requirement: Requirement) {
    return this.requirementsApiService.saveEconomicAnalysis(requirement.id, requirement.economicAnalysis).pipe(
      tap(_ => {
        this.notificationService.successMsg('Economic analysis saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Economic analysis could not be saved.');
      })
    );
  }

  public saveHazmatInfo(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.saveHazmatInfo(requirement.id, requirement.hazmatInfo).pipe(
      tap(_ => {
        this.notificationService.successMsg('Hazmat information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Hazmat information could not be saved.');
      })
    );
  }

  public saveImpactNotProvided(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.saveImpactNotProvided(requirement.id, requirement.impactNotProvided).pipe(
      tap(_ => {
        this.notificationService.successMsg('Impact not provided information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Impact not provided information could not be saved.');
      })
    );
  }

  public saveOtherProposedProjects(requirement: Requirement) {
    return this.requirementsApiService.saveOtherProposedProjects(requirement.id, requirement.otherProposedProjects).pipe(
      tap(_ => {
        this.notificationService.successMsg('Other proposed projects saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Other proposed projects could not be saved.');
      })
    );
  }

  public savePhasingSummary(requirement: Requirement) {
    return this.requirementsApiService.savePhasingSummary(requirement.id, requirement.phasingSummary).pipe(
      tap(_ => {
        this.notificationService.successMsg('Phasing summary saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Phasing summary could not be saved.');
      })
    );
  }

  public saveProjectExplanation(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.saveProjectExplanation(requirement.id, requirement.projectExplanation).pipe(
      tap(_ => {
        this.notificationService.successMsg('Project explanation saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Project explanation could not be saved.');
      })
    );
  }

  public saveRequirementArea(requirement: Requirement): Observable<Requirement> {
    const req: RequirementArea = new RequirementArea();
    req.id = requirement.id;
    req.requirementArea = requirement.requirementArea;
    req.requirementAreaUom = requirement.requirementAreaUom;
    req.substandardArea = requirement.substandardArea;
    req.substandardAreaUom = requirement.substandardAreaUom;
    req.adequateArea = requirement.adequateArea;
    req.adequateAreaUom = requirement.adequateAreaUom;

    return this.requirementsApiService.saveRequirementArea(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Area information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Area information could not be saved.');
      })
    );
  }

  public saveRequirementAttachment(requirement: Requirement, attachment: Attachment) {
    return this.requirementsApiService.saveRequirementAttachment(requirement.id, attachment);
  }

  public saveRequirementAudit(requirement: Requirement): Observable<Requirement> {
    const req: RequirementAudit = new RequirementAudit();
    req.id = requirement.id;
    req.lastAuditDate = requirement.lastAuditDate;
    req.lastAuditBy = requirement.lastAuditBy;

    return this.requirementsApiService.saveRequirementAudit(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Audit information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Audit information could not be saved.');
      })
    );
  }

  public saveRequirementAdditional(requirement: Requirement): Observable<Requirement> {
    const req: RequirementAdditional = new RequirementAdditional();
    req.id = requirement.id;
    req.tagRefList = requirement.tagRefList;

    return this.requirementsApiService.saveRequirementAdditional(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Additional information saved successfully.');
      })
    );
  }

  public saveRequirementClassification(requirement: Requirement): Observable<Requirement> {
    const req: RequirementClassification = new RequirementClassification();
    req.id = requirement.id;
    req.typeRef = requirement.typeRef;
    req.codeRef = requirement.codeRef;
    req.requirementClass = !this.utilService.isNullOrEmpty(requirement.requirementClass) ? requirement.requirementClass : null;
    req.priority = !this.utilService.isNullOrEmpty(requirement.priority) ? requirement.priority : null;
    req.probability = !this.utilService.isNullOrEmpty(requirement.probability) ? requirement.probability : null;
    req.criticality = !this.utilService.isNullOrEmpty(requirement.criticality) ? requirement.criticality : null;
    req.hazardSeverity = !this.utilService.isNullOrEmpty(requirement.hazardSeverity) ? requirement.hazardSeverity : null;
    req.categoryRef = !this.utilService.isNullOrEmpty(requirement.categoryRef) ? requirement.categoryRef : null;
    req.workMethodRef = !this.utilService.isNullOrEmpty(requirement.workMethodRef) ? requirement.workMethodRef : null;
    req.primarySystemRef = requirement.primarySystemRef;
    req.primarySubsystemRef = requirement.primarySubsystemRef;
    req.isFciIndicator = requirement.isFciIndicator;

    return this.requirementsApiService.saveRequirementClassification(req).pipe(
      tap(_ => {
        this.refreshRequirementManagement$.next(true);
        this.notificationService.successMsg('Classification information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Classification information could not be saved.');
      })
    );
  }

  public saveRequirementDescription(requirement: Requirement): Observable<Requirement> {
    const req: RequirementDescription = new RequirementDescription();
    req.id = requirement.id;
    req.description = requirement.description;

    return this.requirementsApiService.saveRequirementDescription(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Description saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Description could not be saved.');
      })
    );
  }

  public saveRequirementExplanation(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementExplanation(requirement.id, requirement.requirementExplanation).pipe(
      tap(_ => {
        this.notificationService.successMsg('Requirement explanation saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Requirement explanation could not be saved.');
      })
    );
  }

  public saveRequirementHeader(requirement: Requirement): Observable<Requirement> {
    const requirementHeader: RequirementHeader = new RequirementHeader();
    requirementHeader.id = requirement.id;
    requirementHeader.title = requirement.title;
    requirementHeader.requirementNumber = requirement.requirementNumber;
    requirementHeader.dmlssRequirementNumber = requirement.dmlssRequirementNumber;
    requirementHeader.facilityRef = requirement.facilityRef;
    requirementHeader.siteRef = requirement.siteRef;
    requirementHeader.interimFacilityNumber = requirement.interimFacilityNumber;
    requirementHeader.facilityTypeRef = requirement.facilityTypeRef;
    requirementHeader.clearAssets = requirement.clearAssets;
    requirementHeader.isPackageInd = requirement.isPackageInd;
    return this.requirementsApiService
      .saveRequirementHeader(requirementHeader)
      .pipe(
        tap(_ => {
          this.refreshRequirementManagement$.next(true);
          this.notificationService.successMsg('Requirement header information saved successfully.');
        })
      );
  }

  public saveRequirementJustification(requirement: Requirement): Observable<Requirement> {
    const req: RequirementJustification = new RequirementJustification();
    req.id = requirement.id;
    req.justification = requirement.justification;

    return this.requirementsApiService.saveRequirementJustification(req).pipe(
      tap(_ => {
        this.notificationService.successMsg('Justification saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Justification could not be saved.');
      })
    );
  }

  public saveRequirementProgram(requirement: Requirement): Observable<Requirement> {
    const requirementProgram: RequirementProgram = new RequirementProgram();
    requirementProgram.id = requirement.id;
    requirementProgram.programType = !this.utilService.isNullOrEmpty(requirement.programType) ? requirement.programType : null;
    requirementProgram.isFciIndicator = requirement.isFciIndicator;
    requirementProgram.engineeringNumber = requirement.engineeringNumber;
    requirementProgram.designFiscalYear = requirement.designFiscalYear;
    requirementProgram.programFiscalYear = requirement.programFiscalYear;
    requirementProgram.requirementSource = requirement.requirementSource;
    requirementProgram.localProjectNumber = requirement.localProjectNumber;
    requirementProgram.otherLocation = requirement.otherLocation;
    requirementProgram.designStatus = requirement.designStatus;
    requirementProgram.designStatusExplanation = requirement.designStatusExplanation;

    return this.requirementsApiService.saveRequirementProgram(requirementProgram).pipe(
      tap(_ => {
        this.notificationService.successMsg('Program information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Program information could not be saved.');
      })
    );
  }

  public saveRequirementRequest(requirement: Requirement): Observable<Requirement> {
    const req: RequirementRequest = new RequirementRequest();
    req.id = requirement.id;
    req.requesterName = requirement.requesterName;
    req.requesterPhoneNumber = requirement.requesterPhoneNumber;
    req.requesterEmail = requirement.requesterEmail;
    req.requesterDesignation = requirement.requesterDesignation;
    req.requestDate = requirement.requestDate;

    return this.requirementsApiService.saveRequirementRequest(req).pipe(
      tap(_ => {
        this.refreshRequirementManagement$.next(true);
        this.notificationService.successMsg('Request information saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Request information could not be saved.');
      })
    );
  }

  public saveRequirementAssets(requirement: Requirement, listToSend: AssetRef[]): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementAssets(requirement.id, listToSend).pipe(
      tap(_ => {
        this.notificationService.successMsg('Equipment saved successfully.');
      }, _ => {
        this.notificationService.errorMsg('Equipment could not be saved.');
      })
    );
  }

  public saveRequirementSections(requirement: Requirement, listToSend: SectionRef[]): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementSections(requirement.id, listToSend).pipe(
      tap(_ => {
        this.notificationService.successMsg('Sections saved successfully.');
      })
    );
  }

  public saveRequirementRooms(requirement: Requirement, listToSend: SpaceRef[]): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementRooms(requirement.id, listToSend).pipe(
      tap(_ => {
        this.refreshRequirementManagement$.next(true);
        this.notificationService.successMsg('Rooms saved successfully.');
      })
    );
  }

  public saveRequirementZones(requirement: Requirement, listToSend: ZoneRef[]): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementZones(requirement.id, listToSend).pipe(
      tap(_ => {
        this.refreshRequirementManagement$.next(true);
        this.notificationService.successMsg('Zones saved successfully.');
      })
    );
  }

  public saveRequirementPackage(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementPackage(requirement.id, this.requirementRefListToSend)
      .pipe(
        tap(_ => {
          this.notificationService.successMsg('Associated requirements saved successfully.');
        })
      );
  }

  public saveNewRequirementPackage(requirement: Requirement, listToSend: RequirementRef[]): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementPackage(requirement.id, listToSend);
  }

  public createRequirement(requirement: Requirement): Observable<Requirement> {
    return this.requirementsApiService.createRequirement(requirement);
  }

  public deletePackage(requirement: Requirement) {
    this.requirementsApiService.deletePackage(requirement.id).subscribe(result => {
      if (result) {
        this.notificationService.successMsg('Package ' + requirement.requirementNumber + ' has been deleted');
      } else {
        this.notificationService.errorMsg('Package ' + requirement.requirementNumber + ' could not be deleted');
      }
      this.refreshRequirementManagement$.next(true);
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    });
  }

  public deleteRequirement(requirement: Requirement) {
    return this.requirementsApiService.deleteRequirement(requirement.id);
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.requirementSelections = [];
    }
    for (let i = 0; i < this.allRequirementSummariesList.length; i++) {
      this.allRequirementSummariesList[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.requirementSelections.indexOf(this.allRequirementSummariesList[i]);
        if (index === -1) {
          this.requirementSelections.push(this.allRequirementSummariesList[i]);
        }
      }
    }
  }

  public createProjectFromRequirement(requirement: Requirement) {
    const isPackage: boolean = requirement.isPackageInd;
    const projectCall: Observable<Project> = isPackage ? this.requirementsApiService.createProjectFromPackage(requirement.id) :
      this.requirementsApiService.createProjectFromRequirement(requirement.id);
    projectCall.subscribe(project => {
      if (project) {
        this.notificationService.successMsg('Project # ' + project.projectNumber + ' has been created');
        this.goToRequirementDetails(requirement.id, true);
      } else {
        this.notificationService.errorMsg('Failed to create a project from this ' + isPackage ? 'package' : 'requirement');
      }
    });
  }

  public createWorkOrderFromRequirement(requirement: Requirement) {
    this.requirementsApiService.createWorkOrderFromRequirement(requirement.id).subscribe(workOrder => {
      if (workOrder) {
        this.notificationService.successMsg('WorkOrder # ' + workOrder.workOrderNumber + ' has been created');
        this.goToRequirementDetails(requirement.id, true);
      } else {
        this.notificationService.errorMsg('Failed to create a work order from this requirement');
      }
    });
  }

  public getRpeAssetsByRequirementId(requirementId: string): Observable<AssetSummary[]> {
    return this.requirementsApiService.getRpeAssetsByRequirementId(requirementId);
  }

  /**
   * Gets the FacilityRefs associated with the selectedRequirement
   */
  public getAssociatedFacilityRefs(requirement: Requirement): Observable<FacilityRef[]> {
    const associatedFacilityRefs$ = (requirement.isPackageInd)
        ? this.requirementsApiService.getAssocFacilityRefsForPackage(requirement.id)
        : of([requirement.facilityRef]);
    return associatedFacilityRefs$
      .pipe(
        tap(facilityRefs => this.associatedFacilityRefs = [...facilityRefs])
      );
  }

  public getRequirementJournals(requirementId: string, destroy$: Subject<boolean>): Observable<Journal[]> {
    return this.requirementsApiService.getRequirementJournals(requirementId)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public saveRequirementJournal(requirementId: string, journal: Journal, destroy$: Subject<boolean>): Observable<Requirement> {
    return this.requirementsApiService.saveRequirementJournal(requirementId, journal)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public deleteRequirementJournal(requirementId: string, journalId: string, destroy$: Subject<boolean>): Observable<Requirement> {
    return this.requirementsApiService.deleteRequirementJournal(requirementId, journalId)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public requirementHasAssociatedWorkOrder(requirement: Requirement): boolean {
    return (requirement.workOrderRef && !this.utilService.isNullOrUndefined(requirement.workOrderRef));
  }

  public setRequirementActive(requirement: Requirement, isActive: boolean, cascade: boolean): Observable<Requirement> {
    return this.requirementsApiService.setRequirementActive(requirement.id, isActive, cascade);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.requirementsApiService.getDocumentTypes();
  }

  public getAllFundingFiscalYears(): Observable<string[]> {
    return this.requirementsApiService.getAllFundingFiscalYears();
  }

  public getFiscalYearsForProgrammedFunds(requirementId: string, contractType: string): Observable<string[]> {
    return this.requirementsApiService.getFiscalYearsForProgrammedFunds(requirementId, contractType);
  }

  public getProjectFundingNodeSummaries(organizationNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.requirementsApiService.getProjectFundingNodeSummaries(organizationNodeId, fiscalYear);
  }

  public getProjectCentersForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string) {
    return this.requirementsApiService.getProjectCentersForProgrammedFunds(requirementId, contractType, fiscalYear);
  }

  public getProjectFundingNodeStatuses(requirementId: string, fundType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.requirementsApiService.getProjectFundingNodeStatuses(requirementId, fundType);
  }


  public getExpenseFundingNodeSummaries(projectFundingNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.requirementsApiService.getExpenseFundingNodeSummaries(projectFundingNodeId, fiscalYear);
  }

  public getExpenseCentersForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.requirementsApiService.getExpenseCentersForProgrammedFunds(requirementId, contractType, fiscalYear, projectFundingNodeId);
  }

  public getCommodityCodeRefs(organizationNodeId: string): Observable<CommodityCodeRef[]> {
    return this.requirementsApiService.getCommodityCodeRefs(organizationNodeId);
  }

  public getCommodityCodesForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string,
                                             expenseFundingNodeId: string): Observable<CommodityCodeRef[]> {
    return this.requirementsApiService.getCommodityCodesForProgrammedFunds(requirementId, contractType, fiscalYear, projectFundingNodeId, expenseFundingNodeId);
  }

  public getOrganizationCodesForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string,
                                                expenseFundingNodeId: string, commodityCodeId: string): Observable<OrganizationCodeRef[]> {
    return this.requirementsApiService.getOrganizationCodesForProgrammedFunds(requirementId, contractType, fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId);
  }

  public saveRequestFunds(requirementId: string, fundList: RealPropertyProjectFund[]): Observable<Requirement> {
    return this.requirementsApiService.saveRequestFunds(requirementId, fundList);
  }

  public saveProgrammedFunds(requirementId: string, fundList: RealPropertyProjectFund[]): Observable<Requirement> {
    return this.requirementsApiService.saveProgrammedFunds(requirementId, fundList);
  }
}
