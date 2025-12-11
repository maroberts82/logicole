import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {RequirementsService} from '../../../services/requirements.service';
import {FacilityService} from '../../../services/facility.service';
import {UtilService} from '../../../../../services/util.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {RequirementRef} from '../../models/requirement-ref.model';
import {Requirement} from '../../models/requirement.model';
import {filter, takeUntil} from 'rxjs/operators';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {RequirementAdditionalDetailsComponent} from '../../components/requirement-additional-details/requirement-additional-details.component';
import {PackageTotals, RequirementBase} from '../common/requirement.base';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {Site} from '../../../models/site.model';
import {FacilityContainer, InstallationContainer, LocationHierarchyContainer, SiteContainer} from '../../../models/location-hierarchy.container';
import {FacilitySummary} from '../../../models/facility-summary.model';
import {FacilityRef} from '../../../models/facility-ref.model';
import {SiteRef} from '../../../models/site-ref.model';
import {RequirementsHeaderComponent} from '../requirements-header/requirements-header.component';
import {Transition} from '@uirouter/core';
import {WindowService} from '../../../../../services/window.service';
import {RequirementEquipmentComponent} from '../../components/requirement-equipment/requirement-equipment.component';
import {RequirementClasses} from '../../models/requirement-classes.enum';

@Component({
  selector: 'lc-new-requirements',
  templateUrl: './new-requirement.component.html',
})
export class NewRequirementComponent extends RequirementBase implements OnInit, OnDestroy {
  @ViewChild('requirementAdditionalDetails') public requirementAdditionalDetails: RequirementAdditionalDetailsComponent;
  @ViewChild('requirementHeaderDetails') public requirementHeaderDetails: RequirementsHeaderComponent;
  @ViewChild('requirementEquipmentComponent') public requirementEquipmentComponent: RequirementEquipmentComponent;
  public requirement: Requirement = new Requirement();

  public isCreatingPackage: boolean = false;
  public packageTotals: PackageTotals = this.getPackageTotals();
  public showRightPanel: boolean = true;
  public locationHierarchyContainer: LocationHierarchyContainer;

  constructor(private logger: LoggerService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService,
              public facilityService: FacilityService,
              public utilService: UtilService,
              public sidePanelService: SidePanelService,
              public requirementsService: RequirementsService,
              public installationSiteApiService: InstallationSiteApiService,
              public installationSiteService: InstallationSiteService,
              public facilityApiService: FacilityApiService,
              public locationHierarchyService: LocationHierarchyService,
              private transition: Transition,
              private windowService: WindowService) {
    super(requirementsService, utilService, notificationService, facilityService, facilityApiService, installationSiteService, installationSiteApiService, locationHierarchyService);
  }

  public ngOnInit(): void {
    const transitionParams = this.transition.params();
    if (transitionParams && transitionParams.requirement) {
      this.requirement = new Requirement(transitionParams.requirement as Requirement);
      this.locationHierarchyContainer = this.updateLocationHierarchyContainer(this.requirement);
    } else {
      this.requirement.requirementClass = RequirementClasses.CONDITION;
      this.requirement.requestDate = new Date();
    }

    this.isCreatingPackage = this.requirement.isPackageInd;
    const requirementSelections = this.requirementsService.requirementSelections;
    this.showRightPanel = requirementSelections && requirementSelections.length > 0;
    if (this.showRightPanel) {
      this.populatePackageDetails();
    }
  }

  private populatePackageDetails() {
    this.getRequirementsList()
      .pipe(
        filter(requirementList => !!requirementList)
      )
      .subscribe(requirementList => {
        this.packageTotals = this.getPackageTotals(requirementList);
        this.requirement = this.populatePackageDefaults(requirementList);
      });
  }

  private populatePackageDefaults(requirementList: Requirement[]): Requirement {
    const editRequirement = this.requirement;
    editRequirement.description = '';
    editRequirement.justification = '';
    editRequirement.assetRefList = [];
    editRequirement.sectionRefList = [];
    editRequirement.zoneRefList = [];
    editRequirement.spaceRefList = [];

    editRequirement.programType = 'Special Projects';
    const endOfLineChar = '\n\n';
    const installationContainer: InstallationContainer = {name: null, installation: null};
    const siteContainer: SiteContainer = {name: null, site: null};
    const facilityContainer: FacilityContainer[] = [];
    requirementList
      .forEach(requirement => {
        editRequirement.description = editRequirement.description + requirement.requirementNumber + ' - ' + requirement.description + endOfLineChar;
        if (!this.utilService.isNullOrEmpty(requirement.justification)) {
          editRequirement.justification = editRequirement.justification  + requirement.requirementNumber + ' - ' + requirement.justification + endOfLineChar;
        }

        const facilityStr = requirement.facilityRef.facilityNumber.trim() + ' - ' + requirement.facilityRef.name.trim() + '\n';
        facilityContainer.push({name: facilityStr, facilityRef: requirement.facilityRef});

        if (!this.utilService.isNullOrEmpty(requirement.assetRefList)) {
              editRequirement.assetRefList = editRequirement.assetRefList.concat(requirement.assetRefList);
        }

        if (!this.utilService.isNullOrEmpty(requirement.sectionRefList)) {
          editRequirement.sectionRefList = editRequirement.sectionRefList.concat(requirement.sectionRefList);
        }

        if (!this.utilService.isNullOrEmpty(requirement.zoneRefList)) {
          editRequirement.zoneRefList = editRequirement.zoneRefList.concat(requirement.zoneRefList);
        }

        if (!this.utilService.isNullOrEmpty(requirement.spaceRefList)) {
          editRequirement.spaceRefList = editRequirement.spaceRefList.concat(requirement.spaceRefList);
        }

        if (!this.utilService.isNullOrEmpty(requirement.impactNotProvided)) {
          editRequirement.impactNotProvided = editRequirement.impactNotProvided + requirement.requirementNumber + ' - ' + requirement.impactNotProvided + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.currentSituation)) {
          editRequirement.currentSituation = editRequirement.currentSituation + requirement.requirementNumber + ' - ' + requirement.currentSituation + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.requirementExplanation)) {
          editRequirement.requirementExplanation = editRequirement.requirementExplanation + requirement.requirementNumber + ' - ' + requirement.requirementExplanation + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.hazmatInfo)) {
          editRequirement.hazmatInfo = editRequirement.hazmatInfo + requirement.requirementNumber + ' - ' + requirement.hazmatInfo + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.projectExplanation)) {
          editRequirement.projectExplanation = editRequirement.projectExplanation + requirement.requirementNumber + ' - ' + requirement.projectExplanation + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.economicAnalysis)) {
          editRequirement.economicAnalysis = editRequirement.economicAnalysis + requirement.requirementNumber + ' - ' + requirement.economicAnalysis + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.phasingSummary)) {
          editRequirement.phasingSummary = editRequirement.phasingSummary + requirement.requirementNumber + ' - ' + requirement.phasingSummary + endOfLineChar;
        }
        if (!this.utilService.isNullOrEmpty(requirement.otherProposedProjects)) {
          editRequirement.otherProposedProjects = editRequirement.otherProposedProjects + requirement.requirementNumber + ' - ' + requirement.otherProposedProjects + endOfLineChar;
        }

        if (editRequirement.siteRef === null) {
          editRequirement.siteRef = requirement.siteRef;
          this.locationHierarchyService.loadLocationHierarchy(requirement.facilityRef.id)
            .subscribe(loc => {
              installationContainer.name = loc.installation.name;
              siteContainer.name = loc.site.code + ' - ' + loc.site.name;

              this.locationHierarchyContainer = {
                installation: installationContainer,
                site: siteContainer,
                facility: facilityContainer,
              };
            });
        }
      });
      return editRequirement;
  }

  public createRequirement() {
    if (this.isValid()) {
      this.requirement.isRecordActive = true;
      const facilityContainer: FacilityContainer =  this.requirementHeaderDetails.locationHierarchyContainer.facility;
      this.requirement.isFciIndicator = this.requirementsService.isFciIndicator;
      if (facilityContainer && facilityContainer.facilitySummary) {
        const facilitySummary: FacilitySummary = facilityContainer.facilitySummary;
        this.requirement.facilityRef = facilityContainer.facilityRef;
        if (facilitySummary.siteRef) {
          this.requirement.siteRef = facilitySummary.siteRef;
        }
        if (facilityContainer.facilityRef) {
          this.requirement.facilityRef = facilityContainer.facilityRef;
        }
      } else {
        this.requirement.facilityRef = (facilityContainer) ? facilityContainer.facilityRef : null;
        const siteContainer: SiteContainer = this.requirementHeaderDetails.locationHierarchyContainer.site;
        this.requirement.siteRef = {
          id: siteContainer.site.id,
          name: siteContainer.site.name,
          rpsuid: siteContainer.site.rpsuid,
        } as any;
      }

      this.requirementsService.createRequirement(this.requirement)
        .pipe(takeUntil(this.destroy$))
        .subscribe(createdRequirement => {
          this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {
            'id': null,
            'requirement': createdRequirement,
          }).then(_ => {
            this.notificationService.successMsg('Requirement ' + createdRequirement.requirementNumber + ' has been created');
          });
          this.requirementsService.refreshRequirementManagement$.next(true);
        }, _ => {
          this.notificationService.errorMsg('Requirement ' + this.requirement.requirementNumber + ' could not be created');
        });
    }
  }
  public createRequirementPackage() {
    if (this.isValid()) {
      this.requirement.isRecordActive = true;
      if (!this.isCreatingPackage) {
        this.requirement.facilityRef = new FacilityRef();
        this.requirement.siteDodaac = this.selectedFacility.siteDodaac;
        this.requirement.facilityRef.facilityNumber = this.selectedFacility.facilityNumber;
        this.requirement.facilityRef.id = this.selectedFacility.id;
        this.requirement.facilityRef.name = this.selectedFacility.name;
        this.requirement.siteRef = new SiteRef();

        const site: Site = this.locationHierarchyContainer.site.site;
        this.requirement.siteRef.id = site.id;
        this.requirement.siteRef.name = site.name;
        this.requirement.siteRef.rpsuid = site.rpsuid;
      } else {
        this.requirement.managedByNodeRef = this.requirementsService.requirementSelections[0].managedByNodeRef;
      }

      this.requirementsService.createRequirement(this.requirement)
        .pipe(takeUntil(this.destroy$))
        .subscribe(createdRequirement => {
          this.notificationService.successMsg('Requirement ' + createdRequirement.requirementNumber + ' has been created');
          this.saveAssociatedRequirements(createdRequirement);
          this.requirementsService.refreshRequirementManagement$.next(true);
        }, _ => {
          this.notificationService.errorMsg('Requirement ' + this.requirement.requirementNumber + ' could not be created');
        });
    }
  }

  private saveAssociatedRequirements(createdRequirement: Requirement) {
    // This takes the items that are in the selected list and creates the list we're going to send
    // to the db.
    const listToSend: RequirementRef[] = [];
    this.requirementsService.requirementSelections.forEach(requirement => {
      const ref: RequirementRef = new RequirementRef();
      ref.requirementNumber = requirement.requirementNumber;
      ref.title = requirement.title;
      ref.id = requirement.id;
      ref.packageRefId = createdRequirement.id;
      listToSend.push(ref);
    });

    this.requirementsService.saveNewRequirementPackage(createdRequirement, listToSend)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requirementPackage => {
        this.windowService.scrollToTop();
        this.requirementsService.requirementSelections = [];
        this.requirementsService.refreshRequirementManagement$.next(true);
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {
          'id': null,
          'requirement': requirementPackage,
        });
      });
  }

  private isValid() {
    let valid: boolean = false;
    if (this.requirementHeaderDetails.requirementHeaderForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementHeaderDetails.requirementHeaderForm));
    } else if (this.requirementAdditionalDetails.requirementRequestForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementAdditionalDetails.requirementRequestForm));
    } else if (this.requirementAdditionalDetails.requirementDescriptionForm.invalid) {
      this.notificationService.warningMsg('A description is required.');
    } else if (this.requirementAdditionalDetails.requirementJustificationForm.invalid) {
      this.notificationService.warningMsg('A justification is required.');
    } else if (this.requirementAdditionalDetails.requirementClassificationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementAdditionalDetails.requirementClassificationForm));
    } else if (this.requirementAdditionalDetails.requirementProgramForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementAdditionalDetails.requirementProgramForm));
    } else {
      valid = true;
    }
    return valid;
  }

  public cancelCreateRequirement() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
  }

  public trackById(index, requirement) {
    return requirement.id;
  }

  public ngOnDestroy() {
    super.ngOnDestroy();
  }
}
