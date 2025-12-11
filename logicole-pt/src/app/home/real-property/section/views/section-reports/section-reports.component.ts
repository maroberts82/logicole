import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Transition} from '@uirouter/core';
import {PermissionService} from '../../../../../services/permission.service';
import {SectionService} from '../../../services/section.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SectionSummary} from '../../models/section-summary.model';
import {SectionReportNames} from '../../models/section-report-names.enum';
import {SearchInput} from '../../../../../models/search-input.model';

@Component({
  selector: 'lc-section-reports',
  templateUrl: './section-reports.component.html'
})
export class SectionReportsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public reportSelection: string = '';
  public reportSectionSummaries: Array<SectionSummary> = [];
  public isLoading: boolean = false;

  @ViewChild('sectionReportsDataWrapper', {static: true}) public sectionReportsDataWrapper: LcDataWrapperComponent;
  public sectionReportsDataSettings: LcDataWrapperSettings = {
    id: 'sectionReportsDataWrapper',
    title: 'Section Information',
    dataFields: [
      {name: 'sectionName', label: 'Section Name', filterable: true, sortable: true, exportable: true },
      {name: 'rpieCount', label: 'RPE Count', filterable: true, sortable: true, exportable: true},
      {name: 'installYear', label: 'Install Year', filterable: true, sortable: true, exportable: true},
      {name: 'sectionRating', label: 'Section Rating', filterable: true, sortable: true, exportable: true},
      {name: 'sectionConditionIndex', label: 'Section CSCI', filterable: true, sortable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', filterable: true, sortable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', filterable: true, sortable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', filterable: true, sortable: true, exportable: true},
      {name: 'system', label: 'Facility System', filterable: true, sortable: true, exportable: true},
      {name: 'subsystem', label: 'Facility Subsystem', filterable: true, sortable: true, exportable: true},
      {name: 'assemblyCategory', label: 'Assembly Category', filterable: true, sortable: true, exportable: true},
      {name: 'componentSubtypeRef.description', label: 'Component Subtype', filterable: true, sortable: true, exportable: true},
      {name: 'floorRef.identifier', label: 'Floor', filterable: true, sortable: true, exportable: true},
      {name: 'id', label: 'Section ID', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Section Name', fieldName: 'sectionName'},
        {header: 'RPE Count', fieldName: 'rpieCount'},
        {header: 'Install Year', fieldName: 'installYear'},
        {header: 'Section Rating', fieldName: 'sectionRating'},
        {header: 'Section CSCI', fieldName: 'sectionConditionIndex'},
        {header: 'Site Name', fieldName: 'siteName'},
        {header: 'Facility Name', fieldName: 'facilityRef.name'},
        {header: 'Facility Number', fieldName: 'facilityRef.facilityNumber'},
        {header: 'Facility System', fieldName: 'system'},
        {header: 'Facility Subsystem', fieldName: 'subsystem'},
        {header: 'Assembly Category', fieldName: 'assemblyCategory'},
        {header: 'Component Subtype', fieldName: 'componentSubtypeRef.description'},
        {header: 'Floor', fieldName: 'floorRef.identifier'},
        {header: 'Section ID', fieldName: 'id'}
      ],
      generateHeaders: true,
      fileName: 'sections',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 100
    },
    isInnerObject: true
  };

  public sectionReportsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private transition: Transition,
              private permissionService: PermissionService,
              private sectionService: SectionService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_VIEW)
      || this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_MANAGEMENT)) {
      if (this.transition.params() && this.transition.params().reportSelection) {
        this.reportSelection = this.transition.params().reportSelection;
      } else {
        this.reportSelection = this.sectionService.dashboardReportSelection || 'Active';
      }
      this.sectionService.dashboardReportSelection = this.reportSelection;
      this.loadReport(this.sectionService.dashboardReportSelection);
    } else {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadReport(reportSelection: string) {
    const searchCriteria: SearchCriterion[] = [];
    let criteria: SearchCriterion = new SearchCriterion();

    this.isLoading = true;
    this.reportSectionSummaries = [];

    if (reportSelection === SectionReportNames.EXTERNAL_LINKED || reportSelection === SectionReportNames.EXTERNAL_NOT_LINKED) {
      criteria.method = 'in';
      criteria.propName = 'linkedToSMS';
      criteria.propValues = [reportSelection === SectionReportNames.EXTERNAL_LINKED];
      searchCriteria.push(criteria);
    }

    // We are only getting active records for all reports.
    criteria = new SearchCriterion();
    criteria.method = 'in';
    criteria.propName = 'recordStatus';
    criteria.propValues = [true];
    searchCriteria.push(criteria);

    const searchInput = new SearchInput();
    searchInput.searchText = '';
    searchInput.searchCriteria = searchCriteria;

    this.sectionService.getSectionReport(searchInput)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(sections => {
        sections.forEach(section => {
          section.sectionRating = this.sectionService.getCondition(section.sectionConditionIndex).displayText;
          this.reportSectionSummaries.push(new SectionSummary(section));
        });
        this.sectionReportsDataWrapper.populateDataList(this.reportSectionSummaries);
      });
  }

  public dataDisplayUpdated(data: SectionSummary[]) {
    this.reportSectionSummaries = data.length ? data : [];
  }

  public onRefresh() {
    this.loadReport(this.reportSelection);
  }

  public onGoToSection(sectionSummary: SectionSummary) {
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': sectionSummary.id});
  }

  public goBack() {
    this.navigationService.back();
  }

}
