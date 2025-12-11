import {Component, OnInit} from '@angular/core';
import {UnspscRecord} from '../../../models/unspsc-record.model';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {AbiTaxonomyApiService} from '../../../services/abi-taxonomy-api.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';

@Component({
  selector: 'lc-set-taxonomy',
  templateUrl: './set-taxonomy.component.html'
})
export class SetTaxonomyComponent implements OnInit {

  public selectedUnspscRecord: UnspscRecord;
  public initialUnspscCode: string;
  public isBusy: boolean;

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private abiTaxonomyApiService: AbiTaxonomyApiService,
              private taxonomyDataService: TaxonomyDataService,
              public abiSelectedRowsService: AbiSelectedRowsService,
              public navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.initialUnspscCode = null;
  }

  public onTaxonomyCancelButtonClicked(): void {
    this.navigationService.back();
  }

  public onTaxonomyUpdateButtonClicked(unspscData: UnspscRecord): void {
    const selectedRowsData = this.abiSelectedRowsService.selectedRowsData;
    let countdown: number = selectedRowsData.length;
    this.isBusy = true;

    for (let i = 0; i < selectedRowsData.length; i++) {
      const record = selectedRowsData[i];
      if (unspscData === null) {
        record.unspscCode = null;
        record.unspscSegment = null;
        record.unspscFamily = null;
        record.unspscClass = null;
        record.unspscCommodity = null;
      } else {
        record.unspscCode = this.taxonomyDataService.getUnspscCode(unspscData);
        record.unspscSegment = unspscData.segmentTitle;
        record.unspscFamily = unspscData.familyTitle;
        record.unspscClass = unspscData.classTitle;
        record.unspscCommodity = unspscData.commodityTitle;
      }
      // remove extraneous field before update
      // delete record.selected;
      record.selected = undefined;
      this.abiStagingManagementService.updateRecord(record).subscribe(() => {
          this.logger.info('Changes have been saved.');
          this.notificationService.successMsg('Record updated successfully.');
          countdown--;
          if (countdown === 0) {
            this.isBusy = false;
            this.navigationService.back();
          }
        }, () => {
          countdown--;
          if (countdown === 0) {
            this.isBusy = false;
            this.navigationService.back();
          }
        }
      );
    }
  }

}
