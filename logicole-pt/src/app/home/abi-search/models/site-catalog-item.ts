export interface SiteCatalogItem {
  siteDodaac: string;
  siteName: string;
  itemId: string;
  manufacturerNm: string;
  manufCatNum: string;
  ndc: string;
  longItemDesc: string;
  sources: Array<any>;
  orderCost: number;
  orderCount: number;
  displayedSosSerialOneSourceInfo: any;
  displayedSosSerialOnePack: string;
}
