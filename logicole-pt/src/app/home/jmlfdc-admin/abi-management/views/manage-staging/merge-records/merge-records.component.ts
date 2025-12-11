import {Component, OnInit} from '@angular/core';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {LoggerService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {UnspscRecord} from '../../../models/unspsc-record.model';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {OfferApiService} from '../../../../ehr/ehr-item-sync/services/offer-api.service';
import {UtilService} from '../../../../../../services/util.service';
import {AbiCatalogStagingRecord} from '../../../models/abi-catalog-staging-record.model';
import {CriticalItemCategoryRef} from '../../../models/critical-item-category-record.model';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-merge-records',
  templateUrl: './merge-records.component.html'
})
export class MergeRecordsComponent implements OnInit {

  public joinStagingRecordsState: any = null;
  private joinRecordRequest: any = null;
  public basicProductInfoCollapsed: boolean = false;
  public descriptiveAttributesCollapsed: boolean = true;
  public packagingCollapsed: boolean = true;
  public relatedTaxonomiesCollapsed: boolean = true;
  public pharmaceuticalProductInformationCollapsed: boolean = true;
  public dataSourceCrossReferencesCollapsed: boolean = true;
  public approvalInformationCollapsed: boolean = true;
  public changeLogCollapsed: boolean = true;
  public showConfirmResetPrompt: boolean = false;
  public recordToCopy: any = null;
  public showTaxonomyControl: boolean = false;
  public unspscCodeToSelect: string;
  public dtcSelectedUnspscRecord: UnspscRecord;
  private initialRecord: any = null;
  public showHasCriticalItemInfo: boolean = false;
  public joinEpiList: Array<string> = [];
  public enterpriseProductPropertyArray = [
    {
      'label': 'Enterprise Product Identifier',
      'property': 'enterpriseProductIdentifier'
    },
    {
      'label': 'Enterprise Product Identifier Type',
      'property': 'enterpriseProductIdentifierType'
    },
  ];
  public unspscGroupObjectArray = [
    {
      'label': 'UNSPSC Code',
      'property': 'unspscCode'
    },
    {
      'label': 'UNSPSC Segment',
      'property': 'unspscSegment'
    },
    {
      'label': 'UNSPSC Family',
      'property': 'unspscFamily'
    },
    {
      'label': 'UNSPSC Class',
      'property': 'unspscClass'
    },
    {
      'label': 'UNSPSC Commodity',
      'property': 'unspscCommodity'
    }
  ];
  public hcpcsGroupObjectArray = [
    {
      'label': 'HCPCS Code',
      'property': 'hcpcsCode'
    },
    {
      'label': 'HCPCS Description',
      'property': 'hcpcsDescription'
    },
    {
      'label': 'HCPCS Status',
      'property': 'hcpcsStatus'
    }
  ];
  public deviceGroupObjectArray = [
    {
      'label': 'Device Code',
      'property': 'deviceCode'
    },
    {
      'label': 'Device Text',
      'property': 'deviceText'
    },
    {
      'label': 'Device Class Code',
      'property': 'deviceClassCode'
    },
    {
      'label': 'Device Class Text',
      'property': 'deviceClassText'
    }
  ];

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              public abiStagingJoinManagementService: AbiStagingJoinManagementApiService,
              public offerService: OfferApiService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiTypeAheadService: AbiTypeaheadApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private taxonomyDataService: TaxonomyDataService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    window.scroll(0, 0);
    this.abiDropDownListsService.loadDropDownLists();
    this.joinStagingRecordsState = this.abiStagingJoinManagementService.joinStagingRecordsState;
    this.initialRecord = JSON.parse(JSON.stringify(this.joinStagingRecordsState.masterRecord));


    this.joinEpiList = [];
    for (const joinCandidate of this.joinStagingRecordsState.joinCandidates) {
      if (joinCandidate != null && joinCandidate.enterpriseProductIdentifier != null){
        this.joinEpiList.push(joinCandidate.enterpriseProductIdentifier);
      }
    }
    this.offerService.getEHREnabledenterpriseProductIdentifierCount(this.joinEpiList).subscribe(response => {

      const count = response;
      if (count > 1) {
        this.notificationService.infoMsg('There are ' + count + ' EHR Enabled Offers related to these EPI when there can be only one.'
          + ' You will have to disable the duplicate EHR Enabled Offers before you finish merging');
      }
    });
    this.initialRecord = this.utilService.deepCopy(this.joinStagingRecordsState.masterRecord);

    if (this.joinStagingRecordsState && this.joinStagingRecordsState.joinCandidates) {
      if (!this.joinStagingRecordsState.masterRecord.criticalItemCategoryRef) {
        this.joinStagingRecordsState.masterRecord.criticalItemCategoryRef = new CriticalItemCategoryRef();
      }
      for (const joinCandidate of this.joinStagingRecordsState.joinCandidates) {
        if (joinCandidate.criticalItemCategoryRef && joinCandidate.criticalItemCategoryRef.id) {
          this.showHasCriticalItemInfo = true;
        }
      }
    }
  }

  public copyRecordToMaster(associatedRecord): void {
    this.recordToCopy = associatedRecord;
    this.showConfirmResetPrompt = true;
  }

  public onConfirmReset(): void {
    // copy values from associatedRecord to this.joinStagingRecordsState.masterRecord
    const existingSiteCount = this.joinStagingRecordsState.masterRecord.siteCount;
    const masterRecordId: string = this.joinStagingRecordsState.masterRecord.id;
    const existingEquipmentCount = this.joinStagingRecordsState.masterRecord.equipmentCount;
    this.joinStagingRecordsState.masterRecord = this.utilService.deepCopy(this.recordToCopy);

    // but don't lose the important state fields of the master record - most importantly the id
    this.joinStagingRecordsState.masterRecord.id = masterRecordId;
    this.joinStagingRecordsState.masterRecord.siteCount = existingSiteCount;
    this.joinStagingRecordsState.masterRecord.equipmentCount = existingEquipmentCount;
    delete this.joinStagingRecordsState.masterRecord.recordIdentifier;

    this.showConfirmResetPrompt = false;
  }

  public onCancelReset(): void {
    this.showConfirmResetPrompt = false;
  }

  public onBackToSearchResultsClicked(): void {
    this.navigationService.back();
  }

  public onSaveMergedRecordClicked(): void {
    this.abiStagingManagementService.updateRecord(this.joinStagingRecordsState.masterRecord).subscribe(() => {
      this.notificationService.successMsg('Changes have been saved.');

      const masterRecordId = this.joinStagingRecordsState.masterRecord.id;
      this.abiStagingJoinManagementService.getJoinStagingRecordsState(masterRecordId).subscribe(response => {
        this.joinStagingRecordsState = response;
        for (let i = 0; i < this.joinStagingRecordsState.joinCandidates.length; i++) {
          this.joinStagingRecordsState.joinCandidates[i].recordIdentifier = this.abiStagingJoinManagementService.getRecordIdentifier(i);
        }
      });
    });
  }

  public onFinalizeMergedRecordClicked(): void {
    this.joinRecordRequest = this.createJoinRecordCommand('merge');
    window.scroll(0, 0);

    this.offerService.getEHREnabledenterpriseProductIdentifierCount(this.joinEpiList).subscribe(response => {
            const count = response;
            if (count > 1) {
                this.notificationService.infoMsg('There are ' + count + ' EHR Enabled Offers related to these EPI when there can be only one.'
                   + ' You will have to disable the duplicate EHR Enabled Offers before you finish merging');
              } else {
                      this.abiStagingJoinManagementService.processJoinRecordCommand(this.joinRecordRequest).subscribe(() => {
                      this.notificationService.infoMsg('Master record has been created.');
                      this.navigationService.back();
                    });
              }
    });
  }

  private createJoinRecordCommand(mode: string): any {
    const joinRecordRequest = {
      'mode': mode,
      'childRecords': this.createChildRecordList(),
      'masterRecord': this.joinStagingRecordsState.masterRecord
    };
    delete joinRecordRequest.masterRecord.recordIdentifier;
    delete joinRecordRequest.masterRecord.id;

    return joinRecordRequest;
  }

  public onEditUnspscDataButtonClicked(): void {
    this.unspscCodeToSelect = this.joinStagingRecordsState.masterRecord.unspscCode;
    this.logger.debug('CLICKING EDIT UNSPSC DATA BUTTON. SETTING UNSPSC CODE TO SELECT TO ' + this.unspscCodeToSelect);
    this.showTaxonomyControl = true;
  }

  private createChildRecordList(): Array<any> {
    const childRecordList = [];
    const joinCandidates = this.abiStagingJoinManagementService.joinStagingRecordsState.joinCandidates;
    for (let i = 0; i < joinCandidates.length; i++) {
      const stagingRecord = joinCandidates[i];
      childRecordList.push(stagingRecord.id);
    }
    return childRecordList;
  }

  public onTaxonomyCancelButtonClicked(): void {
    this.showTaxonomyControl = false;
  }

  public onTaxonomyUpdateButtonClicked(unspscRecord: UnspscRecord): void {
    this.dtcSelectedUnspscRecord = unspscRecord;
    const record = this.joinStagingRecordsState.masterRecord;
    if (this.dtcSelectedUnspscRecord === null) {
      record.unspscCode = null;
      record.unspscSegment = null;
      record.unspscFamily = null;
      record.unspscClass = null;
      record.unspscCommodity = null;
    } else {
      record.unspscCode = this.taxonomyDataService.getUnspscCode(this.dtcSelectedUnspscRecord);
      record.unspscSegment = this.dtcSelectedUnspscRecord.segmentTitle;
      record.unspscFamily = this.dtcSelectedUnspscRecord.familyTitle;
      record.unspscClass = this.dtcSelectedUnspscRecord.classTitle;
      record.unspscCommodity = this.dtcSelectedUnspscRecord.commodityTitle;
    }
    this.showTaxonomyControl = false;
  }

}
