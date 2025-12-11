import {Source} from './site-catalog-source-record.model';

export class SiteCatalogRecord {
  public id: string;
  public itemId: string;
  public shortItemDesc: string;
  public longItemDesc: string;
  public manufacturerNm: string;
  public manufCatNum: string;
  public nsn: string;
  public ndc: string;
  public enterpriseProductIdentifier: string;
  public productSeqId: number;
  public enterpriseItemIdentifier: string;
  public deleteInd: string;
  public sources: Source[] = [];



  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.itemId = obj && obj.itemId;
    this.shortItemDesc = obj && obj.shortItemDesc;
    this.longItemDesc = obj && obj.longItemDesc;
    this.manufacturerNm = obj && obj.manufacturerNm;
    this.manufCatNum = obj && obj.manufCatNum;
    this.nsn = obj && obj.nsn;
    this.ndc = obj && obj.ndc;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.productSeqId = obj && obj.productSeqId;
    this.enterpriseItemIdentifier = obj && obj.enterpriseItemIdentifier;
    this.deleteInd = obj && obj.deleteInd;
    this.sources = obj && obj.sourceModel || [];
  }


}
