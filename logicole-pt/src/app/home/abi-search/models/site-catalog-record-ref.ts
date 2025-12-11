import {ABiCatalogRecordRef} from './abi-catalog-record-ref';

export class SiteCatalogRecordRef {
  public siteDodaac: string;
  public itemSerial: number;
  public itemId: string;
  public shortItemDescription: string;
  public abiCatalogStagingRecordRef: ABiCatalogRecordRef;
}
