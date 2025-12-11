import {Component, Input} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-abi-catalog-record-readonly',
  templateUrl: './abi-catalog-record-readonly.component.html'
})
export class AbiCatalogRecordReadonlyComponent {

  @Input()
  public abiCatalogRecordModel: any;
  public basicProductInfoCollapsed: boolean = false;
  public descriptiveAttributesCollapsed: boolean = true;
  public packagingCollapsed: boolean = true;
  public relatedTaxonomiesCollapsed: boolean = true;
  public pharmaceuticalProductInformationCollapsed: boolean = true;
  public dataSourceCrossReferencesCollapsed: boolean = true;
  public approvalInformationCollapsed: boolean = true;
  public changeLogCollapsed: boolean = true;

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              public abiDropDownListsService: DropDownListsApiService) {
  }

  public printProductImageRecord(rowData: any): string {
    return JSON.stringify(rowData, null, 3);
  }

  public printProductDocumentationRecord(rowData: any): string {
    return JSON.stringify(rowData, null, 3);
  }

  public allowPublishedRecordEditing(): boolean {
    if ((this.abiCatalogRecordModel === null) || (this.abiCatalogRecordModel === undefined)) {
      return false;
    }
    return ((this.abiCatalogRecordModel.recordStatus === 'Published') &&
      (this.abiStagingManagementService.allowPublishedRecordEditing));
  }

}
