import {Component, OnInit} from '@angular/core';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-view-merge-details',
  templateUrl: './view-merge-details.component.html'
})
export class ViewMergeDetailsComponent implements OnInit {

  public joinStagingRecordsState: any;
  public basicProductInfoCollapsed = false;
  public descriptiveAttributesCollapsed = true;
  public packagingCollapsed = true;
  public relatedTaxonomiesCollapsed = true;
  public pharmaceuticalProductInformationCollapsed = true;
  public dataSourceCrossReferencesCollapsed = true;
  public approvalInformationCollapsed = true;
  public changeLogCollapsed = true;
  public showHasCriticalItemInfo: boolean = false;
  public unspscObjectArray = [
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
  public hcpcsObjectArray = [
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
  public deviceInfoObjectArray = [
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
  public boundPrintSecondaryProductIdentifier: Function;
  public boundPrintString: Function;
  public boundPrintProductDocumentation: Function;

  constructor(private abiStagingJoinManagementService: AbiStagingJoinManagementApiService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.boundPrintSecondaryProductIdentifier = this.printSecondaryProductIdentifier.bind(this);
    this.boundPrintString = this.printString.bind(this);
    this.boundPrintProductDocumentation = this.printProductDocumentation.bind(this);
    this.joinStagingRecordsState = this.abiStagingJoinManagementService.joinStagingRecordsState;

    if (this.joinStagingRecordsState && this.joinStagingRecordsState.joinCandidates) {
      for (const joinCandidate of this.joinStagingRecordsState.joinCandidates) {
        if (joinCandidate.criticalItemCategoryRef && joinCandidate.criticalItemCategoryRef.id) {
          this.showHasCriticalItemInfo = true;
        }
      }
    }
  }

  public onBackToSearchResultsClicked(): void {
    this.navigationService.back();
  }

  private printSecondaryProductIdentifier(rowData: any): string {
    return rowData.identifier + ' (' + rowData.identifierType + ')';
  }

  private printString(rowData: any) {
    return rowData;
  }

  private printProductDocumentation(rowData: any): string {
    return (rowData.documentName +
      ' (Type: ' + rowData.documentType +
      ', Filename: ' + rowData.fileName) +
      ', URL: ' + rowData.documentURL + ')';
  }

}
