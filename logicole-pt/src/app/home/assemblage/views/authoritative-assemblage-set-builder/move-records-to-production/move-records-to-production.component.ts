import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {AuthoritativeAssemblageStagingService} from '../../../services/authoritative-assemblage-staging.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {AuthoritativeAssemblageStagingApiService} from '../../../services/authoritative-assemblage-staging-api.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AuthoritativeAssemblage} from '../../../models/authoritative-assemblage.model';

@Component({
  selector: 'lc-move-records-to-production',
  templateUrl: './move-records-to-production.component.html'
})
export class MoveRecordsToProductionComponent implements OnInit {
  private SELECTED_ROW_CLASS = 'ag-row-selected';
  public loadingData: boolean = false;
  public confirmMessage: string;
  private confirmMode: string;
  public selectedRowIds: Array<any> = null;
  @ViewChild('approvedAuthoritativeAssemblagesDataWrapper', {static: true})
  public approvedAuthoritativeAssemblagesDataWrapper: LcDataWrapperComponent;
  public approvedAuthoritativeAssemblagesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'approvedAuthoritativeAssemblagesDataWrapper',
    title: 'Authoritative Assemblage Staging: Approved Results',
    dataFields: [
      {label: 'Identifier', name: 'identifier', sortable: true, filterable: true, exportable: true},
      {label: 'Increment', name: 'increment', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true, exportable: true},
      {label: 'Sub Assemblage', name: 'subAssemblage', sortable: true, filterable: true, exportable: true},
      {label: 'Associated Organization', name: 'associatedOrganization', sortable: true, filterable: true, exportable: true},
      {label: 'Stock Number', name: 'stockNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'workflowState.currentStep.name', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      fileName: 'stagingApprovedAuthoritativeAssemblages',
      generateHeaders: true,
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  public yesNoMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };
  public authoritativeAssemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild('yesNoMessageBox', {static: true})
  public yesNoMessageBox: LcMessageBoxComponent;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public authoritativeAssemblageStagingService: AuthoritativeAssemblageStagingService,
              private authoritativeAssemblageStagingApiService: AuthoritativeAssemblageStagingApiService,
              private assemblageApiService: AssemblageApiService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.executeSearch();
  }

  private executeSearch(): void {
    this.selectedRowIds = [];
    this.loadingData = true;
    this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries = [];
    this.authoritativeAssemblageStagingApiService.getApprovedSearchResultsAndAggregations(
      this.buildSearchCriteria())
      .pipe(
        finalize(() => {
          this.loadingData = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    const searchCriterion: SearchCriterion = {
      propName: 'status',
      propValues: ['Approved'],
      method: 'in'
    };
    searchCriteria.push(searchCriterion);
    return searchCriteria;
  }

  private processSearchResponse(response) {
    this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries = response.results;
    this.approvedAuthoritativeAssemblagesDataWrapper.populateDataList(this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries);
    this.loadingData = false;
  }

  public authoritativeAssemblageSearchDataDisplayUpdated(data: any): void {
    this.authoritativeAssemblageStagingService.displayedAssemblageSearchSummaries = data.length ? data : [];
  }

  public onMoveSelectedAuthoritativeAssemblagesToProductionClicked(): void {
    this.authoritativeAssemblageStagingApiService.getAuthoritativeAssemblagesByKeyFields(this.selectedRowIds).subscribe(response => {
      this.confirmMessage = '';
      const existingAssemblages = response;

      if (existingAssemblages.length > 0) {
        this.confirmMessage = 'The following Authoritative Assemblages with Identifier, Increment, and Sub Assemblage already exist and will be overwritten:' + '<br/>';
        for (let i = 0; i < existingAssemblages.length; i++) {
          const existingAssemblage = new AuthoritativeAssemblage(existingAssemblages[i]);
          this.confirmMessage = this.confirmMessage + existingAssemblage.identifier + ' ' + existingAssemblage.increment + ' ' + existingAssemblage.subAssemblage + '<br/>';
        }
      }

      if (existingAssemblages.length > 0) {
        this.confirmMessage = this.confirmMessage + '<br/>';
      }
      this.confirmMessage = this.confirmMessage + 'Are you sure you wish to publish the selected Authoritative Assemblages?';
      this.confirmMode = 'PublishSelected';
      this.yesNoMessageBox.showDialog();
    });
  }

  public onMoveAllAuthoritativeAssemblagesToProductionClicked(): void {

    this.authoritativeAssemblageStagingApiService.getAuthoritativeAssemblagesByKeyFields([]).subscribe(response => {
      this.confirmMessage = '';
      const existingAssemblages = response;

      if (existingAssemblages.length > 0) {
        this.confirmMessage = 'The following Authoritative Assemblages with Identifier, Increment, and Sub Assemblage already exist and will be overwritten:' + '<br/>';
        for (let i = 0; i < existingAssemblages.length; i++) {
          const existingAssemblage = new AuthoritativeAssemblage(existingAssemblages[i]);
          this.confirmMessage = this.confirmMessage + existingAssemblage.identifier + ' ' + existingAssemblage.increment + ' ' + existingAssemblage.subAssemblage + '<br/>';
        }
      }

      if (existingAssemblages.length > 0) {
        this.confirmMessage = this.confirmMessage + '<br/>';
      }
      this.confirmMessage = this.confirmMessage + 'Are you sure you wish to publish all of the approved Authoritative Assemblages?';
      this.confirmMode = 'PublishAll';
      this.yesNoMessageBox.showDialog();
    });
  }

  public yesNoMessageBoxButtonClicked(action: string): void {
    if (action === 'Yes') {
      switch (this.confirmMode) {
        case 'PublishSelected':
          this.onMoveSelectedAuthoritativeAssemblagesToProduction();
          break;
        case 'PublishAll':
          this.onMoveAllAuthoritativeAssemblagesToProduction();
          break;
        default:
          break;
      }
    }
  }

  public onMoveSelectedAuthoritativeAssemblagesToProduction(): void {
    this.authoritativeAssemblageStagingApiService.moveStagingAuthoritativeAssemblagesToProduction(this.selectedRowIds).subscribe(response => {
      this.showResponseMessages(response);
      this.executeSearch();
    });
  }

  public onMoveAllAuthoritativeAssemblagesToProduction(): void {
    this.authoritativeAssemblageStagingApiService.moveApprovedStagingAuthoritativeAssemblagesToProduction().subscribe(response => {
      this.showResponseMessages(response);
      this.executeSearch();
    });
  }

  private showResponseMessages(response): void {
    if (response.idsThatWereMoved && response.idsThatWereMoved.length) {
      this.notificationService.successMsg(`${response.idsThatWereMoved.length} Authoritative Assemblages were published to the production catalog.`);
    }
    if (response.idsThatWereNotMoved && response.idsThatWereNotMoved.length) {
      this.notificationService.warningMsg(`${response.idsThatWereNotMoved.length} Authoritative Assemblages could not be published to the production catalog.`);
    }
  }

  public clickRow(row: HTMLTableRowElement, authoritativeAssemblage: any): void {
    const classList = row.classList;
    if (classList.contains(this.SELECTED_ROW_CLASS)) {
      classList.remove(this.SELECTED_ROW_CLASS);
      const index = this.selectedRowIds.indexOf(authoritativeAssemblage.id);
      this.selectedRowIds.splice(index, 1);
    } else {
      classList.add(this.SELECTED_ROW_CLASS);
      this.selectedRowIds.push(authoritativeAssemblage.id);
    }
  }

}
