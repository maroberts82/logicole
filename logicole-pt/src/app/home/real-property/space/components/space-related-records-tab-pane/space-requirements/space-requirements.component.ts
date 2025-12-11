import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {RequirementsService} from '../../../../services/requirements.service';
import {SpaceService} from '../../../../services/space.service';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RequirementSummary} from '../../../../requirements/models/requirement-summary.model';
import {ElementConstants} from '../../../../../../constants';
import {PermissionService} from '../../../../../../services/permission.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-space-requirements',
  templateUrl: './space-requirements.component.html',
  styles: []
})
export class SpaceRequirementsComponent implements OnInit, OnDestroy {
  public roomRequirements: RequirementSummary[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedRequirements: boolean = false;

  @ViewChild('requirementsDataWrapper')
  public requirementsDataWrapper: LcDataWrapperComponent;
  public requirementsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'requirementsDataWrapper',
    title: 'Related Requirements',
    isInnerObject: true,
    isCollapsible: true,
    dataFields: [
      {label: 'Requirement Number', name: 'requirementNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Title', name: 'title', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'requirementType', sortable: true, filterable: true, exportable: true},
      {label: 'Site', name: 'siteName', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Name', name: 'facilityName', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Number', name: 'facilityNumber', sortable: true, filterable: true, exportable: true},
      {label: 'RPUID', name: 'facilityRpuid', sortable: true, filterable: true, exportable: true},
      {label: 'Requester', name: 'requester', sortable: true, filterable: true, exportable: true},
      {label: 'Request Date', name: 'requestDateFormatted', sortable: true, filterable: true, exportable: true},
      {label: 'Priority', name: 'requirementPriority', sortable: true, filterable: true, exportable: true},
      {label: 'Record Status', name: 'isRecordActiveFormatted', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {header: 'Requirement Number', fieldName: 'requirementNumber'},
        {header: 'Title', fieldName: 'title'},
        {header: 'Type', fieldName: 'requirementType'},
        {header: 'Site', fieldName: 'siteName'},
        {header: 'Facility Name', fieldName: 'facilityName'},
        {header: 'Facility Number', fieldName: 'facilityNumber'},
        {header: 'RPUID', fieldName: 'facilityRpuid'},
        {header: 'Requester', fieldName: 'requester'},
        {header: 'Request Date', fieldName: 'requestDateFormatted'},
        {header: 'Priority', fieldName: 'requirementPriority'},
        {header: 'Record Status', fieldName: 'isRecordActiveFormatted'},
      ],
      generateHeaders: true,
      fileName: 'roomRequirements',
      exportAsExcelCsv: false,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild('requirementsTable', {static: true})
  public requirementsTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(public requirementsService: RequirementsService,
              public spaceService: SpaceService,
              private permissionService: PermissionService,
              public utilService: UtilService,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit() {
    this.canViewRequirementDetails();
    this.loadRoomRequirements();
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
      this.spaceService.refreshRequirementsList$,
      this.populateRequirements.bind(this));
  }

  public loadRoomRequirements() {
    this.populateRequirements();
  }

  public populateRequirements(): void {
    this.roomRequirements = [];
    this.requirementsService.getRequirementSummariesByRoomId(this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe(requirements => {
      this.roomRequirements = [];
      for (let i = 0; requirements != null && i < requirements.length; i++) {
        requirements[i].isRecordActiveFormatted = this.utilService.getActiveFormatted(requirements[i].recordStatus);
        requirements[i].requestDateFormatted = this.datePipe.transform(requirements[i].requestDate);
        this.roomRequirements.push(requirements[i]);
      }

      if (this.requirementsDataWrapper) {
        this.requirementsDataWrapper.populateDataList(this.roomRequirements);
      }
    });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.roomRequirements = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateRequirements();
  }

  public onRequirementSummaryClick(selectedRequirement: RequirementSummary): void {
    if (selectedRequirement != null) {
      this.requirementsService.goToRequirementDetails(selectedRequirement.id);
    }
  }
}
