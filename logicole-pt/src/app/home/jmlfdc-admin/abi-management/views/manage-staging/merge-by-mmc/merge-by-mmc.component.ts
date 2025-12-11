import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {StateNavigationService} from '../../../../../../services/core';
import {RouteConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-merge-by-mmc',
  templateUrl: './merge-by-mmc.component.html'
})
export class MergeByMmcComponent implements OnInit {

  public loadingData: boolean = false;
  public mergeData: Array<any> = [];
  public joinStagingRecordsState: any = null;
  public numberOfMergePossibilities: number;

  constructor(private logger: LoggerService,
              private abiStagingJoinManagementService: AbiStagingJoinManagementApiService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.getMergePossibilitiesByMmc();
  }

  public getMergePossibilitiesByMmc(): void {
    this.loadingData = true;
    this.mergeData = null;
    this.abiStagingJoinManagementService.getMergePossibilitiesByMmc().subscribe(response => {
        this.mergeData = response;
        this.numberOfMergePossibilities = this.mergeData.length;
        this.loadingData = false;
      },
      () => this.loadingData = false
    );
  }

  public onAssociatedRecordClick(mergeData, selectedRecord): void {
    const recordIdList = [];
    for (let i = 0; i < mergeData.stagingRecords.length; i++) {
      recordIdList.push(mergeData.stagingRecords[i].id);
    }
    const preferredId = selectedRecord.id;
    const initiateJsonSettings = {
      recordIdsToJoin: recordIdList,
      preferredRecordId: preferredId
    };

    this.abiStagingJoinManagementService.initiateJoinRecordProcess(initiateJsonSettings).subscribe(response => {
      this.joinStagingRecordsState = response;
      for (let i = 0; i < this.joinStagingRecordsState.joinCandidates.length; i++) {
        this.joinStagingRecordsState.joinCandidates[i].recordIdentifier = this.abiStagingJoinManagementService.getRecordIdentifier(i);
      }
      this.abiStagingJoinManagementService.joinStagingRecordsState = this.joinStagingRecordsState;
      this.abiStagingJoinManagementService.showFinalizeMergedRecordButton = true;
      this.abiStagingJoinManagementService.showSaveMergedRecordButton = false;
      this.navigationService.navigateTo(RouteConstants.ABI_STAGING_MERGE_RECORDS);
    });
  }

}
