import {Injectable} from '@angular/core';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {AreaConstants} from '../models/area-constants';
import {AreaType} from '../models/area-type';

@Injectable({
  providedIn: 'root'
})
export class FacetSelectorService {

  // todo use separate facet maps for live and archive
  private facetMap: Map<string, Array<FacetConfigurationAndOptions>>;
  private searchableFieldMap: Map<string, Array<string>>;

  private equipmentSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Customer',
        aggregationIdentifier: 'customer',
        elasticSearchFieldName: 'customer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentNumber',
        elasticSearchFieldName: 'documentNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'ECN',
        aggregationIdentifier: 'ecn',
        elasticSearchFieldName: 'ecn',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Item Id',
        aggregationIdentifier: 'itemId',
        elasticSearchFieldName: 'itemId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Transaction Code',
        aggregationIdentifier: 'transactionCode',
        elasticSearchFieldName: 'transactionCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Transaction Reason',
        aggregationIdentifier: 'transactionReasonType',
        elasticSearchFieldName: 'transactionReasonType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Transaction Reason Code',
        aggregationIdentifier: 'transactionReasonTypeCode',
        elasticSearchFieldName: 'transactionReasonTypeCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Transaction Reversed',
        aggregationIdentifier: 'transactionReversed',
        elasticSearchFieldName: 'transactionReversed',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'User Id',
        aggregationIdentifier: 'userId',
        elasticSearchFieldName: 'userId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public equipmentSearchFields: string[] = [
    'Customer Id',
    'Customer Name',
    'Document Number',
    'Equipment Control Number (ECN)',
    'Item Id',
    'Transaction Code',
    'Transaction Reason Code',
    'Transaction Reason Description',
    'Transaction Reversed',
    'User Id'
  ];

  public mmSearchFields: string[] = [
    'Call Number',
    'Contract Number',
    'Document Number',
    'Fiscal Year',
    'Fund Center',
    'Fund Code',
    'Item Description',
    'Item Id',
    'Legacy User Id',
    'Local Contract Number',
    'Refund Code',
    'Source of Supply Code',
    'Source of Supply Type',
    'Stratification State Code',
    'Stratification State Type',
    'Supplier Name',
    'Transaction Code',
    'Transaction Code Description',
    'Unit of Purchase Code'
  ];

  private materialMgmtSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Call Number',
        aggregationIdentifier: 'callNumber',
        elasticSearchFieldName: 'callNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Contract Number',
        aggregationIdentifier: 'contractNumber',
        elasticSearchFieldName: 'contractNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Date Occurred',
        aggregationIdentifier: 'occurredDate',
        elasticSearchFieldName: 'occurredDate',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentNumber',
        elasticSearchFieldName: 'documentNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'DoDAAC',
        aggregationIdentifier: 'dodaac',
        elasticSearchFieldName: 'dodaac',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fund Center',
        aggregationIdentifier: 'fundCenter',
        elasticSearchFieldName: 'fundCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Item Description',
        aggregationIdentifier: 'itemDescription',
        elasticSearchFieldName: 'itemDescription',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Item Id',
        aggregationIdentifier: 'itemId',
        elasticSearchFieldName: 'itemId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Legacy User Id',
        aggregationIdentifier: 'userId',
        elasticSearchFieldName: 'userId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Local Contract Number',
        aggregationIdentifier: 'localContractNum',
        elasticSearchFieldName: 'localContractNum',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Quantity',
        aggregationIdentifier: 'quantity',
        elasticSearchFieldName: 'quantity',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Refund Code',
        aggregationIdentifier: 'refundCode',
        elasticSearchFieldName: 'refundCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Source of Supply Code',
        aggregationIdentifier: 'sourceOfSupplyCode',
        elasticSearchFieldName: 'sourceOfSupplyCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Source of Supply Type',
        aggregationIdentifier: 'sourceOfSupplyTypeCode',
        elasticSearchFieldName: 'sourceOfSupplyTypeCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Stratification State Code',
        aggregationIdentifier: 'stratStateCode',
        elasticSearchFieldName: 'stratStateCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Stratification State Type Code',
        aggregationIdentifier: 'stratTypeCode',
        elasticSearchFieldName: 'stratTypeCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Supplier Name',
        aggregationIdentifier: 'supplierName',
        elasticSearchFieldName: 'supplierName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Total',
        aggregationIdentifier: 'total',
        elasticSearchFieldName: 'total',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Transaction Code',
        aggregationIdentifier: 'transactionCode',
        elasticSearchFieldName: 'transactionCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Transaction Reversed',
        aggregationIdentifier: 'reverseTransaction',
        elasticSearchFieldName: 'reverseTransaction',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Unit of Purchase Code',
        aggregationIdentifier: 'unitOfPurchaseCode',
        elasticSearchFieldName: 'unitOfPurchaseCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Unit of Purchase Price',
        aggregationIdentifier: 'unitOfPurchasePrice',
        elasticSearchFieldName: 'unitOfPurchasePrice',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  private financeSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentId',
        elasticSearchFieldName: 'documentId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Event Type',
        aggregationIdentifier: 'businessEventType',
        elasticSearchFieldName: 'businessEventType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Organization Name',
        aggregationIdentifier: 'managedByNodeRef.name',
        elasticSearchFieldName: 'managedByNodeRef.name',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'User Name',
        aggregationIdentifier: 'userName',
        elasticSearchFieldName: 'userName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  private projectSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Commodity Name',
        aggregationIdentifier: 'commodityName',
        elasticSearchFieldName: 'commodityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentId',
        elasticSearchFieldName: 'documentId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Event Type',
        aggregationIdentifier: 'businessEventType',
        elasticSearchFieldName: 'businessEventType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Expense Center',
        aggregationIdentifier: 'expenseCenter',
        elasticSearchFieldName: 'expenseCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Name',
        aggregationIdentifier: 'facilityName',
        elasticSearchFieldName: 'facilityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Number',
        aggregationIdentifier: 'facilityNumber',
        elasticSearchFieldName: 'facilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Milestone',
        aggregationIdentifier: 'milestoneCode',
        elasticSearchFieldName: 'milestoneCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Project Center',
        aggregationIdentifier: 'projectCenter',
        elasticSearchFieldName: 'projectCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'User Name',
        aggregationIdentifier: 'userName',
        elasticSearchFieldName: 'userName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  private requirementSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Commodity Name',
        aggregationIdentifier: 'commodityName',
        elasticSearchFieldName: 'commodityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentId',
        elasticSearchFieldName: 'documentId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Event Type',
        aggregationIdentifier: 'businessEventType',
        elasticSearchFieldName: 'businessEventType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Expense Center',
        aggregationIdentifier: 'expenseCenter',
        elasticSearchFieldName: 'expenseCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Name',
        aggregationIdentifier: 'facilityName',
        elasticSearchFieldName: 'facilityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Number',
        aggregationIdentifier: 'facilityNumber',
        elasticSearchFieldName: 'facilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Project Center',
        aggregationIdentifier: 'projectCenter',
        elasticSearchFieldName: 'projectCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Requirement Type',
        aggregationIdentifier: 'requirementType',
        elasticSearchFieldName: 'requirementType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'User Name',
        aggregationIdentifier: 'userName',
        elasticSearchFieldName: 'userName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];


  private workOrderSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Classification',
        aggregationIdentifier: 'classificationType',
        elasticSearchFieldName: 'classificationType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Commodity Name',
        aggregationIdentifier: 'commodityName',
        elasticSearchFieldName: 'commodityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentId',
        elasticSearchFieldName: 'documentId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Event Type',
        aggregationIdentifier: 'businessEventType',
        elasticSearchFieldName: 'businessEventType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Expense Center',
        aggregationIdentifier: 'expenseCenter',
        elasticSearchFieldName: 'expenseCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Name',
        aggregationIdentifier: 'facilityName',
        elasticSearchFieldName: 'facilityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Number',
        aggregationIdentifier: 'facilityNumber',
        elasticSearchFieldName: 'facilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Project Center',
        aggregationIdentifier: 'projectCenter',
        elasticSearchFieldName: 'projectCenter',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'User Name',
        aggregationIdentifier: 'userName',
        elasticSearchFieldName: 'userName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  private orderSearchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Document Number',
        aggregationIdentifier: 'documentId',
        elasticSearchFieldName: 'documentId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Event Type',
        aggregationIdentifier: 'businessEventType',
        elasticSearchFieldName: 'businessEventType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Customer Item Identifier',
        aggregationIdentifier: 'customerItemIdentifier',
        elasticSearchFieldName: 'customerItemIdentifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'User Name',
        aggregationIdentifier: 'userName',
        elasticSearchFieldName: 'userName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];



  constructor() {
    this.facetMap = new Map<string, Array<FacetConfigurationAndOptions>>();
    this.searchableFieldMap = new Map<string, Array<string>>();
    this.initializeFacetGroups();
    this.initializeSearchableFields();
  }

  private initializeFacetGroups() {

    // TODO: It would be nice to get this from the BT somehow
    this.facetMap.set(AreaConstants.MATERIAL_MANAGEMENT, this.materialMgmtSearchFacets);
    this.facetMap.set(AreaConstants.FINANCE, this.financeSearchFacets);
    this.facetMap.set(AreaConstants.EQUIPMENT, this.equipmentSearchFacets);  // TODO: Get Equipment's facets
    this.facetMap.set(AreaConstants.WORKORDER, this.workOrderSearchFacets);
    this.facetMap.set(AreaConstants.REAL_PROPERTY_REQUIREMENT, this.requirementSearchFacets);
    this.facetMap.set(AreaConstants.REAL_PROPERTY_PROJECT, this.projectSearchFacets);
    this.facetMap.set(AreaConstants.ORDER, this.orderSearchFacets);
    // TODO: Add others
  }

  private initializeSearchableFields() {
    // TODO: It would be nice to get this from the BT somehow
    this.searchableFieldMap.set(AreaConstants.MATERIAL_MANAGEMENT, this.mmSearchFields);
    this.searchableFieldMap.set(AreaConstants.EQUIPMENT, this.equipmentSearchFields);

    // TODO: Add others
  }

  public getFacets(areaType: AreaType) {
    return this.facetMap.get(areaType.area);
  }

  public getSearchableFields(areaType?: AreaType) {
    if (areaType){
      return this.searchableFieldMap.get(areaType.area);
    } else {
      return [];
    }
  }


}
