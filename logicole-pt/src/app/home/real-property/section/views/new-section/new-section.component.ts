import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {SectionDetailsComponent} from '../section-details/section-details.component';
import {Section} from '../../models/section.model';
import {SectionData} from '../../models/section-data.model';
import {SectionComments} from '../../models/section-comments.model';
import {SectionAudit} from '../../models/section-audit.model';
import {SectionSystemInformationAndClassification} from '../../models/section-system-information-and-classification.model';
import {SectionService} from '../../../services/section.service';
import {SectionHeader} from '../../models/section-header.model';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {SectionAddition} from '../../models/section-addition.model';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';

@Component({
  selector: 'lc-new-section',
  templateUrl: './new-section.component.html',
  styles: []
})
export class NewSectionComponent implements OnInit, OnDestroy {

  @ViewChild('newSectionDetails', {static: true}) public newSectionDetails: SectionDetailsComponent;

  public newSection: Section = new Section();
  public sectionHeaderEdit: SectionHeader;
  public sectionSystemInformationEdit: SectionSystemInformationAndClassification = new SectionSystemInformationAndClassification();
  public sectionDataEdit: SectionData = new SectionData();
  public sectionCommentsEdit: SectionComments = new SectionComments();
  public sectionAuditEdit: SectionAudit = new SectionAudit();
  public sectionAdditionEdit: SectionAddition = new SectionAddition();
  public sectionCustomFieldValuesEdit: CustomFieldValue[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private facilityApiService: FacilityApiService,
              public sectionService: SectionService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelCreateSection() {
    this.sectionService.addingNewSectionLikeSelectedSection = false;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
  }

  public createSection() {
    if (this.allChildComponentsAreValid()) {
      this.retrieveDataFromChildComponents();

      if (!this.utilService.isNullOrEmpty(this.newSection.facilityRef.id)) {
        this.facilityApiService.getFacilityById(this.newSection.facilityRef.id).pipe(takeUntil(this.destroy$)).subscribe(facility => {
          const yearBuilt: Date = new Date(facility.yearBuilt);
          const facilityYearBuilt: number = yearBuilt.getFullYear();

          if (!this.utilService.isNullOrEmpty(this.newSection.installYear) && parseInt(this.newSection.installYear, 10) < facilityYearBuilt) {
            this.notificationService.errorMsg('Install Year must be equal to or later than the year the Facility was built (' + facilityYearBuilt + ').');
          } else {
            this.sectionService.isSectionNameUnique(
              this.newSection.facilityRef.id, this.newSection.id, this.newSection.sectionName,
              this.newSection.systemRef.id, this.newSection.subsystemRef.id,
              this.newSection.assemblyCategoryRef.id, this.newSection.componentSubtypeRef.id)
              .pipe(takeUntil(this.destroy$))
              .subscribe(isSectionNameUnique => {
                if (isSectionNameUnique) {
                  this.newSection.externalSystemSectionGuid = null;
                  this.sectionService.createSection(this.newSection).pipe(takeUntil(this.destroy$)).subscribe(createdSection => {
                    this.sectionService.setSelectedSection(createdSection);
                    this.notificationService.successMsg('Section ' + this.sectionService.selectedSection.sectionName + ' has been created');
                    this.sectionService.refreshSectionManagementDataRequired$.next(true);
                    this.sectionService.pagedSectionIds = [];
                    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': this.sectionService.selectedSection.id});
                  }, _ => {
                    this.notificationService.errorMsg('Section ' + this.sectionService.selectedSection.sectionName + ' could not be created');
                    this.newSectionDetails.sectionCoreTabPane.sectionCustomFieldValues.getAllCustomFieldValuesCallback.emit();
                  });
                  this.sectionService.addingNewSectionLikeSelectedSection = false;
                } else {
                  this.notificationService.errorMsg('The Section Name is not unique');
                }
              }, () => {
                this.newSectionDetails.sectionCoreTabPane.sectionCustomFieldValues.getAllCustomFieldValuesCallback.emit();
              });
          }
        }, () => {
          this.newSectionDetails.sectionCoreTabPane.sectionCustomFieldValues.getAllCustomFieldValuesCallback.emit();
        });
      }
    }
  }

  private allChildComponentsAreValid(): boolean {
    let valid: boolean;
    // check one child component at a time - so errors are caught in user-friendly top-to-bottom order
    if (this.newSectionDetails.isValid()) {
      if (this.newSectionDetails.sectionCoreTabPane.sectionSystemInformation.isValid()) {
        if (this.newSectionDetails.sectionCoreTabPane.sectionData.isValid()) {
          if (this.newSectionDetails.sectionCoreTabPane.sectionComments.isValid()) {
            if (this.newSectionDetails.sectionCoreTabPane.sectionAudit.isValid()) {
              if (this.newSectionDetails.sectionCoreTabPane.sectionAdditionalDetails.isValid()) {
                if (this.newSectionDetails.sectionCoreTabPane.sectionCustomFieldValues.isValid()) {
                  valid = true;
                } else {
                  valid = false;
                }
              } else {
                valid = false;
              }
            } else {
              valid = false;
            }
          } else {
            valid = false;
          }
        } else {
          valid = false;
        }
      } else {
        valid = false;
      }
    } else {
      valid = false;
    }
    return valid;
  }

  private retrieveDataFromChildComponents() {
    // initialize
    this.sectionHeaderEdit = new SectionHeader();
    this.sectionSystemInformationEdit = new SectionSystemInformationAndClassification();
    this.sectionDataEdit = new SectionData();
    this.sectionCommentsEdit = new SectionComments();
    this.sectionAuditEdit = new SectionAudit();
    this.sectionAdditionEdit = new SectionAddition();

    this.sectionHeaderEdit = this.newSectionDetails.getSectionHeaderEdit();
    this.sectionSystemInformationEdit = this.newSectionDetails.sectionCoreTabPane.sectionSystemInformation.getSectionSystemInformationEdit();
    this.sectionDataEdit = this.newSectionDetails.sectionCoreTabPane.sectionData.getSectionDataEdit();
    this.sectionCommentsEdit = this.newSectionDetails.sectionCoreTabPane.sectionComments.getSectionCommentsEdit();
    this.sectionAuditEdit = this.newSectionDetails.sectionCoreTabPane.sectionAudit.getSectionAuditEdit();
    this.sectionAdditionEdit = this.newSectionDetails.sectionCoreTabPane.sectionAdditionalDetails.getSectionAdditionEdit();
    this.newSectionDetails.sectionCoreTabPane.sectionCustomFieldValues.stripNullAndEmptyCustomFieldValues();
    this.sectionCustomFieldValuesEdit = this.newSectionDetails.sectionCoreTabPane.sectionCustomFieldValues.customFieldValuesEdit;

    // build up the newSection
    this.newSection = new Section();

    this.newSection.sectionName = this.sectionHeaderEdit.sectionName;
    this.newSection.facilityRef = this.sectionHeaderEdit.facilityRef;
    this.newSection.floorRef = this.sectionHeaderEdit.floorRef;
    this.newSection.tagRefList = this.sectionHeaderEdit.tagRefList;
    this.newSection.isRecordActive = this.sectionHeaderEdit.isRecordActive;

    // System Information and Classification
    //
    this.newSection.systemRef = this.sectionSystemInformationEdit.systemRef;
    this.newSection.subsystemRef = this.sectionSystemInformationEdit.subsystemRef;
    this.newSection.assemblyCategoryRef = this.sectionSystemInformationEdit.assemblyCategoryRef;
    this.newSection.componentSubtypeRef = this.sectionSystemInformationEdit.componentSubtypeRef;
    // primitives
    this.newSection.subsystemConditionIndex =
      this.newSectionDetails.sectionCoreTabPane.sectionSystemInformation.newSubsystemConditionIndex;
    this.newSection.systemConditionIndex =
      this.newSectionDetails.sectionCoreTabPane.sectionSystemInformation.newSystemConditionIndex;
    this.newSection.systemReplacementCost =
      this.newSectionDetails.sectionCoreTabPane.sectionSystemInformation.newSystemReplacementCost;
    this.newSection.subsystemReplacementCost =
      this.newSectionDetails.sectionCoreTabPane.sectionSystemInformation.newSubsystemReplacementCost;

    // Section Information
    //
    this.newSection.quantity_1 = this.sectionDataEdit.quantity_1;
    this.newSection.measurementUnit_1 = this.sectionDataEdit.measurementUnit_1;
    this.newSection.sectionReplacementCost = this.sectionDataEdit.sectionReplacementCost;
    this.newSection.installYear = this.sectionDataEdit.installYear;
    this.newSection.installYearEstimatedInd = this.sectionDataEdit.installYearEstimatedInd;
    this.newSection.renewalYear = this.sectionDataEdit.renewalYear;
    this.newSection.renewalYearEstimatedInd = this.sectionDataEdit.renewalYearEstimatedInd;
    this.newSection.sectionAge = this.sectionDataEdit.sectionAge;
    this.newSection.sectionConditionIndex = this.sectionDataEdit.sectionConditionIndex;
    this.newSection.remainingServiceLife = this.sectionDataEdit.remainingServiceLife;
    this.newSection.designLife = this.sectionDataEdit.designLife;
    this.newSection.designLifeRemaining = this.sectionDataEdit.designLifeRemaining;
    this.newSection.sectionConditionIndex = this.sectionDataEdit.sectionConditionIndex;
    this.newSection.isLinkedToSMS = this.sectionDataEdit.isLinkedToSMS;

    // Rest of it
    //
    this.newSection.comments = this.sectionCommentsEdit.comments;

    this.newSection.lastAuditBy = this.sectionAuditEdit.lastAuditBy;
    this.newSection.lastAuditDate = this.sectionAuditEdit.lastAuditDate;
    this.newSection.tagRefList = this.sectionAdditionEdit.tagRefList;
    this.newSection.customFieldValues = this.sectionCustomFieldValuesEdit;
    this.logger.debug('--->', this.newSection.customFieldValues);
  }
}
