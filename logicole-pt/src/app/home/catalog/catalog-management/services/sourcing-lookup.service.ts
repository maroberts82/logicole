import {Injectable} from '@angular/core';
import {CatalogNotesApiService} from './catalog-notes-api.service';

@Injectable(
  {providedIn: 'root'}
)
export class SourcingLookupService {
  public supplierIdentifierTypeMap: Map<string, string>;

  constructor() {
    this.buildSupplierIdentifierTypeMap();
  }

  private buildSupplierIdentifierTypeMap(): void {
    this.supplierIdentifierTypeMap = new Map<string, string>();
    this.supplierIdentifierTypeMap.set('MFG/PN', 'Manufacturer Catalog Number');
    this.supplierIdentifierTypeMap.set('NDC', 'National Drug Code');
    this.supplierIdentifierTypeMap.set('VCN', 'Supplier Catalog Number');
    this.supplierIdentifierTypeMap.set('UCC/EA', 'Global Trade Item Number');
    this.supplierIdentifierTypeMap.set('NSN', 'National Stock Number');
    this.supplierIdentifierTypeMap.set('LOC', 'Local Catalog Item Identifier');
  }

}
