import {SellerRef} from '../../../fulfillment/models/seller-ref.model';
import {Item} from '../../models/item.model';
import {EnterpriseSourcingRef} from '../../models/enterprise-sourcing-ref.model';
import {CommodityCodeRef} from '../../models/commodity-code-ref.model';
import {ItemRef} from '../../models/item-ref.model';
import {ItemSummary} from '../../item-management/models/item-summary.model';
import { BuyerRef } from 'app/home/order/models/buyer-ref.model';
import {PackagingDetail} from '../../../jmlfdc-admin/abi-management/models/packaging-detail.model';
import {Catalog} from '../../models/catalog.model';
import {CatalogItem} from '../../models/catalog-item.model';

export class CatalogSummary {
  public id: string;
  public buyerRef: BuyerRef;
  public catalogItemIdentifier: string = '';
  public enterpriseProductIdentifier: string = ``;
  public item: Item;
  public enterpriseSourcingIdentifier: string = '';
  public oneTimeBuy: boolean;
  public sellerPackageQuantity: number;
  public sellerPackageUnit: string = '';
  public sellerPackageUnitText: string = '';
  public price: number;
  public isPreferredSource: boolean;
  public sellerRef: SellerRef;
  // public enterpriseSourcingRef: EnterpriseSourcingRef;
  public commodityCodeRef: CommodityCodeRef;
  public itemRef: ItemRef;
  public itemSummary: ItemSummary;
  public itemPackaging: PackagingDetail;
  public source:string;
  public sourceValue:number;

  // PT only
  public selected: boolean = false;

  constructor(obj?: CatalogSummary) {
    this.id = obj && obj.id || '';
    this.buyerRef = obj && obj.buyerRef || new BuyerRef();
    this.catalogItemIdentifier = obj && obj.catalogItemIdentifier || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.item = obj && obj.item || new Item();
    this.enterpriseSourcingIdentifier = obj && obj.enterpriseSourcingIdentifier || '';
    this.oneTimeBuy = obj && obj.oneTimeBuy || false;
    this.sellerPackageQuantity = obj && obj.sellerPackageQuantity || 0;
    this.sellerPackageUnit = obj && obj.sellerPackageUnit || '';
    this.sellerPackageUnitText = obj && obj.sellerPackageUnitText || '';
    this.price = obj && obj.price || 0;
    this.isPreferredSource = obj && obj.isPreferredSource;
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    // this.enterpriseSourcingRef = obj && obj.enterpriseSourcingRef || new EnterpriseSourcingRef();
    this.commodityCodeRef = obj && obj.commodityCodeRef || new CommodityCodeRef();
    this.itemRef = obj && obj.itemRef || new ItemRef();
    this.itemSummary = obj && obj.itemSummary || new ItemSummary();
    this.itemPackaging = obj && obj.itemPackaging || new PackagingDetail();
    this.source = obj && obj.source || '';
    this.sourceValue = obj && obj.sourceValue || 0;

    // PT only
     this.selected = obj && obj.selected || false;
  }

  public static createSummary(obj?: CatalogItem): CatalogSummary {
    const summary: CatalogSummary = new CatalogSummary();

    summary.id = obj && obj.id || '';
    summary.buyerRef = obj && obj.buyerRef || new BuyerRef();
    summary.catalogItemIdentifier = obj && obj.catalogItemIdentifier || '';
    // summary.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    summary.item = obj && obj.item || new Item();
    // summary.enterpriseSourcingIdentifier = obj && obj.enterpriseSourcingIdentifier || '';
    // summary.oneTimeBuy = obj && obj.oneTimeBuy || false;
    summary.sellerPackageQuantity = obj && obj.sellerPackageQuantity || 0;
    summary.sellerPackageUnit = obj && obj.sellerPackageUnit || '';
    summary.sellerPackageUnitText = obj && obj.sellerPackageUnitText || '';
    summary.price = obj && obj.price || 0;
    summary.isPreferredSource = obj && obj.isPreferredSource;
    summary.sellerRef = obj && obj.sellerRef || new SellerRef();
    // summary.enterpriseSourcingRef = obj && obj.enterpriseSourcingRef || new EnterpriseSourcingRef();
    summary.commodityCodeRef = obj && obj.commodityCodeRef || new CommodityCodeRef();
    summary.itemRef = obj && obj.itemRef || new ItemRef();
    summary.itemSummary = obj && obj.itemSummary || new ItemSummary();
    summary.itemPackaging = obj && obj.itemPackaging || new PackagingDetail();

    return summary;
  }


}
