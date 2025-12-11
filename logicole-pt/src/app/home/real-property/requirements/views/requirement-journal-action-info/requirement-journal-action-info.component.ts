import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {RequirementJournalAction} from '../../../requirements/models/requirement-journal-action-model';
import {ElementConstants, RouteConstants} from '../../../../../constants';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil, tap} from 'rxjs/operators';
import {RequirementsTabs, TabGroups, TabManagerService} from '../../../../../services/tab-manager.service';

@Component({
  selector: 'lc-requirement-journal-action-info',
  templateUrl: './requirement-journal-action-info.component.html'
})
export class RequirementJournalActionInfoComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public requirementJournalActionList: Array<RequirementJournalAction> = [];
  public isLoading: boolean = false;
  public requirementViewElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW;

  @ViewChild('requirementJournalActionDataWrapper', {static: true})
  public requirementJournalActionDataWrapper: LcDataWrapperComponent;
  public requirementJournalActionDataSettings: LcDataWrapperSettings = {
    id: 'requirementJournalActionDataWrapper',
    title: 'Requirement Journal Actions Due Info',
    headerButtons: [],
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Requirement Title', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'requiredDate', label: 'Required Date', sortable: true, filterable: true, exportable: true},
      {name: 'journalAction', label: 'Journal Action', sortable: true, filterable: true, exportable: true},
      {name: 'journalSubject', label: 'Journal Subject', sortable: true, filterable: true, exportable: true},
      {name: 'journalDate', label: 'Journal Date', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActive', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'requirementNumber', label: 'Requirement Number'},
        {name: 'title', label: 'Requirement Title'},
        {name: 'siteName', label: 'Site name'},
        {name: 'requiredDate', label: 'Required Date'},
        {name: 'journalAction', label: 'Journal Action'},
        {name: 'journalSubject', label: 'Journal Subject'},
        {name: 'journalDate', label: 'Journal Date'},
        {name: 'isRecordActive', label: 'Record Status'}
      ],
      sortDirection: '',
      defaultSortField: 'requiredDate'
    },
    exportSettings: {
      columns: [
        {header: 'Requirement Number', fieldName: 'requirementNumber'},
        {header: 'Requirement Title', fieldName: 'title'},
        {header: 'Site Name', fieldName: 'siteName'},
        {header: 'Required Date', fieldName: 'requiredDate'},
        {header: 'Journal Action', fieldName: 'journalAction'},
        {header: 'Journal Subject', fieldName: 'journalSubject'},
        {header: 'Journal Date', fieldName: 'journalDate'},
        {header: 'Record Status', fieldName: 'isRecordActive'}
      ],
      generateHeaders: true,
      fileName: 'requirementJournalActionInfo',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    isInnerObject: true
  };

  constructor(private requirementsService: RequirementsService,
              private requirementsApiService: RequirementsApiService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private tabManagerService: TabManagerService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.requirementViewElement)) {
      this.loadData();
      this.subscribeToRefresh();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public dataDisplayUpdated(data: RequirementJournalAction[]): void {
    if (data && data.length > 0) {
      this.requirementJournalActionList = data || [];
    }
  }

  public onRequirementJournalActionClick(requirement: RequirementJournalAction) {
    this.requirementsService.getRequirementById(requirement.id)
      .subscribe(result => {
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {
          'id': null,
          'requirement': result,
        }).then(_ => {
          this.tabManagerService.setSelectedTab(TabGroups.RP_REQUIREMENTS, RequirementsTabs.journalsTab.id);
        });
      });
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public onRefresh() {
    this.loadData();
  }

  public trackActions(index: number, record: RequirementJournalAction) {
    return record.id;
  }

  private loadData() {
    this.isLoading = true;

    this.requirementsApiService.getRequirementsByJournalActionInfo().pipe(
      tap(() => {
        this.isLoading = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((requirementJournalActions: RequirementJournalAction[]) => {
      this.requirementJournalActionList = requirementJournalActions;
      if (this.requirementJournalActionDataWrapper) {
        this.requirementJournalActionDataWrapper.populateDataList(this.requirementJournalActionList);
      }

    });

  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requirementsService.refreshJournalActionStats$,
      this.loadData.bind(this));
  }
}


