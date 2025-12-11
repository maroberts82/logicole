import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {SectionService} from '../../../../services/section.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RequirementSummary} from '../../../../requirements/models/requirement-summary.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-section-requirements',
  templateUrl: './section-requirements.component.html',
  styles: []
})

export class SectionRequirementsComponent implements OnInit, OnDestroy {
  public sectionRequirementSummaries: RequirementSummary[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedRequirements: boolean = false;
  public loadingRequirementSummaryList: boolean = false;

  @ViewChild('requirementsDataWrapper')
  public requirementsDataWrapper: LcDataWrapperComponent;
  public requirementsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'requirementsDataWrapper',
    title: 'Related Requirements',
    isInnerObject: false,
    dataFields: [
      {label: 'Requirement Number', name: 'requirementNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Title', name: 'title', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'requirementType', sortable: true, filterable: true, exportable: true},
      {label: 'Site', name: 'siteName', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Name', name: 'facilityName', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Number', name: 'facilityNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Requester', name: 'requester', sortable: true, filterable: true, exportable: true},
      {label: 'Request Date', name: 'requestDate', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {label: 'Priority', name: 'requirementPriority', sortable: true, filterable: true, exportable: true},
      {label: 'Record Status', name: 'isRecordActiveFormatted', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: "Filter Requirements",
      ariaLabel: "Filter Requirements"
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'sectionRequirements',
      exportAsExcelCsv: false
    },
    isCollapsible: true,
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild('requirementsTable', {static: true})
  public requirementsTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public sectionService: SectionService,
              public utilService: UtilService){
  }

  public ngOnInit() {
    this.canViewRequirementDetails();
    this.loadSectionRequirements();
    this.subscribeToRequirementsAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewRequirementDetails() {
    this.canViewSelectedRequirements = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);
  }
  public subscribeToRequirementsAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
    this.sectionService.refreshRequirementsList$,
    this.populateRequirements.bind(this));
  }

  public loadSectionRequirements() {
    this.populateRequirements();
  }

  public populateRequirements(): void {
    this.sectionRequirementSummaries = [];
    this.loadingRequirementSummaryList = true;
    this.sectionService.getRequirementsBySectionId(this.sectionService.selectedSection.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requirements => {
        for (let i: number = 0; requirements != null && i < requirements.length; i++) {
          const requirementSummary: RequirementSummary = new RequirementSummary();
          requirementSummary.id = requirements[i].id;
          requirementSummary.requirementNumber = requirements[i].requirementNumber;
          requirementSummary.title = requirements[i].title;

          if (!this.utilService.isNullOrUndefined(requirements[i].typeRef)) {
            requirementSummary.requirementType = requirements[i].typeRef.code;
          }

          if (!this.utilService.isNullOrUndefined(requirements[i].siteRef)) {
            requirementSummary.siteName = requirements[i].siteRef.name;
          }

          if (!this.utilService.isNullOrUndefined(requirements[i].facilityRef)) {
            requirementSummary.facilityName = requirements[i].facilityRef.name;
            requirementSummary.facilityNumber = requirements[i].facilityRef.facilityNumber;
          }

          requirementSummary.requester = requirements[i].requesterName;
          requirementSummary.requestDate = requirements[i].requestDate;
          requirementSummary.requirementPriority = requirements[i].priority;
          requirementSummary.isRecordActiveFormatted = this.utilService.getActiveFormatted(requirements[i].isRecordActive);

          const filtered = this.sectionRequirementSummaries.filter(obj => {
            return obj.id === requirementSummary.id;
          });
          if (filtered.length === 0) {
            this.sectionRequirementSummaries.push(requirementSummary);
          }
        }
        if (this.requirementsDataWrapper) {
          this.requirementsDataWrapper.populateDataList(this.sectionRequirementSummaries);
        }
        this.loadingRequirementSummaryList = false;
      });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.sectionRequirementSummaries = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateRequirements();
  }

  public onRequirementSummaryClick(selectedRequirementSummary: RequirementSummary): void {
    if (selectedRequirementSummary != null ) {
      this.sectionService.goToRequirement(selectedRequirementSummary.id);
    }
  }
}

