import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants, RouteConstants} from '../../../../../constants';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil, tap} from 'rxjs/operators';
import {RequirementRequestAction} from '../../models/requirement-request-action';
import {
  RequirementsTabs,
  TabGroups,
  TabManagerService
} from '../../../../../services/tab-manager.service';

@Component({
  selector: 'lc-requirements-request-action-info',
  templateUrl: './requirements-request-action-info.component.html',
})
export class RequirementsRequestActionInfoComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public requirementRequestActionList: Array<RequirementRequestAction> = [];
  public isLoading: boolean = false;
  public requirementViewElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW;

  @ViewChild('requirementRequestActionDataWrapper', {static: true})
  public requirementRequestActionDataWrapper: LcDataWrapperComponent;
  public requirementRequestActionDataSettings: LcDataWrapperSettings = {
    id: 'requirementRequestActionDataWrapper',
    title: 'Requirement Request Actions',
    headerButtons: [],
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Requirement Title', sortable: true, filterable: true, exportable: true},
      {name: 'typeRef.code', label: 'Requirement Type', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'requestDate', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'priority', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'programFiscalYear', label: 'Work Fiscal Year', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'requirementNumber', label: 'Requirement Number'},
        {name: 'title', label: 'Requirement Title'},
        {name: 'typeRef.code', label: 'Requirement Type'},
        {name: 'siteRef.name', label: 'Site name'},
        {name: 'facilityRef.name', label: 'Facility Name'},
        {name: 'facilityRef.facilityNumber', label: 'Facility Number'},
        {name: 'requestDate', label: 'Request Date'},
        {name: 'priority', label: 'Priority'},
        {name: 'programFiscalYear', label: 'Work Fiscal Year'}
      ],
      sortDirection: '',
      defaultSortField: 'requestDate'
    },
    exportSettings: {
      columns: [
        {header: 'Requirement Number', fieldName: 'requirementNumber'},
        {header: 'Requirement Title', fieldName: 'title'},
        {header: 'Requirement Type', fieldName: 'typeRef.code'},
        {header: 'Site Name', fieldName: 'siteRef.name'},
        {header: 'Facility Name', fieldName: 'facilityRef.name'},
        {header: 'Facility Number', fieldName: 'facilityRef.facilityNumber'},
        {header: 'Request Date', fieldName: 'requestDate'},
        {header: 'Priority', fieldName: 'priority'},
        {header: 'Work Fiscal Year', fieldName: 'programFiscalYear'}
      ],
      generateHeaders: true,
      fileName: 'requirementRequestActionInfo',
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

  public dataDisplayUpdated(data: RequirementRequestAction[]): void {
    if (data && data.length > 0) {
      this.requirementRequestActionList = data || [];
    }
  }

  public onRequirementRequestActionClick(requirement: RequirementRequestAction) {
    this.requirementsService.getRequirementById(requirement.id)
      .subscribe(result => {
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {
          'id': null,
          'requirement': result,
        }).then(_ => {
        this.tabManagerService.setSelectedTab(TabGroups.RP_REQUIREMENTS, RequirementsTabs.workflowTab.id);
      });
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public onRefresh() {
    this.loadData();
  }

  public trackActions(index: number, record: RequirementRequestAction) {
    return record.id;
  }

  private loadData() {
    this.isLoading = true;

    this.requirementsApiService.getRequirementsByRequestActionInfo().pipe(
      tap(() => {
        this.isLoading = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((requirementRequestActions: RequirementRequestAction[]) => {
      this.requirementRequestActionList = requirementRequestActions;
      if (this.requirementRequestActionDataWrapper) {
        this.requirementRequestActionDataWrapper.populateDataList(this.requirementRequestActionList);
      }

    });

  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requirementsService.refreshRequestActionStats$,
      this.loadData.bind(this));
  }
}

