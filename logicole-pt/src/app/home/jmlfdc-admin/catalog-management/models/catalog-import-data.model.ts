import {PackagingDetail} from '../../abi-management/models/packaging-detail.model';
import {BuyerRef} from '../../../order/models/buyer-ref.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {ItemRef} from '../../../catalog/models/item-ref.model';
import {SellerRef} from '../../../fulfillment/models/seller-ref.model';

export class CatalogImportData {
  public id: string;

  public requestId: string;
  public requestDate: Date;
  public isProcessed: boolean;
  public processedDate: Date;
  public processingStatus: string;

  public itemSerial: string;
  public itemId: string;
  public manufacturerName: string;
  public manufacturerCatalogNumber: string;
  public ndc: string;
  public longItemDescription: string;
  public shortItemDescription: string;
  public commodityClassName: string;
  public burdenedPriceAmount: number;
  public ipPackCode: string;
  public ipPackQuantity: number;
  public abiPackCode: string;
  public supplierName: string;
  public enterpriseProductIdentifier: string;
  public abiManufacturerName: string;
  public abiManufacturerCatalogNumber: string;
  public supplierItemIdentifier:string;

  // PT ONLY
  public selected: boolean;

  constructor(obj?: CatalogImportData) {
    this.requestId = obj && obj.requestId;
    this.requestDate = obj && obj.requestDate;
    this.isProcessed = obj && obj.isProcessed;
    this.processedDate = obj && obj.processedDate;
    this.processingStatus = obj && obj.processingStatus;

    this.itemSerial = obj && obj.itemSerial;
    this.itemId = obj && obj.itemId;
    this.manufacturerName = obj && obj.manufacturerName;
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber;
    this.ndc = obj && obj.ndc;
    this.longItemDescription = obj && obj.longItemDescription;
    this.shortItemDescription = obj && obj.shortItemDescription;
    this.commodityClassName = obj && obj.commodityClassName;
    this.burdenedPriceAmount = obj && obj.burdenedPriceAmount;
    this.ipPackCode = obj && obj.ipPackCode;
    this.ipPackQuantity = obj && obj.ipPackQuantity;
    this.abiPackCode = obj && obj.abiPackCode;
    this.supplierName = obj && obj.supplierName;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.abiManufacturerName = obj && obj.abiManufacturerName;
    this.abiManufacturerCatalogNumber = obj && obj.abiManufacturerCatalogNumber;
    this.supplierItemIdentifier = obj && obj.supplierItemIdentifier;
  }
}
