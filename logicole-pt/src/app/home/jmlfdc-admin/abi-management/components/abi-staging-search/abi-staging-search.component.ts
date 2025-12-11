import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';

@Component({
  selector: 'lc-abi-staging-search',
  templateUrl: './abi-staging-search.component.html'
})
export class AbiStagingSearchComponent implements OnInit {

  @Input()
  public showSearchButton: boolean;
  public searchInput: string = '';
  public viewModes: Array<string> = null;
  public selectedViewMode: string = null;
  public matchOptions: Array<string> = null;
  public selectedMatchOption: string = null;
  @Output()
  public searchCriteriaChanged: EventEmitter<any> = new EventEmitter<any>();
  @Output()
  public searchButtonClicked: EventEmitter<any> = new EventEmitter<any>();

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private abiRecordNavigationService: AbiRecordNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.initializeViewMode();
    this.initializeMatchOption();
    this.initializeSearchInput();
    this.onSearchCriteriaChanged();
  }

  public searchButtonIsVisible(): boolean {
    let result: boolean = false;
    if (this.showSearchButton !== undefined) {
      result = this.showSearchButton;
    }
    return result;
  }

  public onMatchOptionChanged(matchOption: string) {
    this.selectedMatchOption = matchOption;
    this.onSearchCriteriaChanged();
  }

  public onViewModeChanged(viewMode: string) {
    this.selectedViewMode = viewMode;
    this.onSearchCriteriaChanged();
  }

  public onSearchButtonClicked() {
    const searchCriteria = {
      matchOption: this.selectedMatchOption,
      viewMode: this.selectedViewMode,
      searchCriteria: this.searchInput,
    };
    this.searchButtonClicked.emit(searchCriteria);
  }

  private initializeViewMode() {
    this.viewModes = [];
    const modeStrings = this.abiStagingManagementService.getViewModeStrings();
    for (let i = 0; i < modeStrings.length; i++) {
      this.viewModes.push(modeStrings[i]);
    }
    let lastViewMode = this.abiStagingManagementService.lastViewMode;
    if (this.utilService.isNullOrEmpty(lastViewMode)) {
      lastViewMode = this.viewModes[0];
    }
    this.selectedViewMode = lastViewMode;
  }

  private initializeMatchOption() {
    this.matchOptions = [];
    const matchStrings = this.abiStagingManagementService.getMatchOptionStrings();
    for (let i = 0; i < matchStrings.length; i++) {
      this.matchOptions.push(matchStrings[i]);
    }
    let lastMatchOption = this.abiStagingManagementService.lastMatchOption;
    if (this.utilService.isNullOrEmpty(lastMatchOption)) {
      lastMatchOption = this.matchOptions[0];
    }
    this.selectedMatchOption = lastMatchOption;
  }

  private initializeSearchInput() {
    this.searchInput = this.abiRecordNavigationService.getLastSearchFilter();
    if (this.utilService.isNullOrEmpty(this.searchInput)) {
      this.searchInput = '';
    }
  }

  public onSearchCriteriaChanged(): void {
    const searchCriteria = {
      matchOption: this.selectedMatchOption,
      viewMode: this.selectedViewMode,
      searchCriteria: this.searchInput,
    };
    this.searchCriteriaChanged.emit(searchCriteria);
  }

}
