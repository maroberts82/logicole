import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {CriticalItemCategoryRef} from '@lc-abi-models';
import {PackageUnit} from '../../../abi-search/models/package-unit.model';

@Injectable(
  {providedIn: 'root'}
)
export class PackagingLabelsService {
  public labels: any = {};

  constructor() {
    this.labels = {
      enterprisePackageIdentifier: 'Enterprise Package Identifier',
      gtin: 'Global Trade Item Number (GTIN)',
      gudidIdentifierType: 'Global Unique Device Identification Database (GUDID) Identifier Type',
      packageQuantity: 'Package Quantity',
      packageUnit: 'Package Unit',
      packageUnitText: 'Package Unit Text',
      packageUnitDescription: 'Package Unit Description',
      nsns: 'National Stock Numbers (NSNs)',
      otherPackageIdentifiers: 'Other Package Identifiers',
      barcodes: 'Barcodes',
      packageUnitQuantity: 'Packaging',
      innerPackMultiple: 'Inner Pack Multiple',
      doseOrUseCount: 'Dose or Use Count',
      packCubeUnitAmount: 'Cube',
      packWeightUnitAmount: 'Weight',
      packHeightUnitAmount: 'Height',
      packWidthUnitAmount: 'Width',
      packLengthUnitAmount: 'Length',

      enterpriseProductIdentifier: 'Enterprise Product Identifier',
      enterpriseProductIdentifierType: 'Enterprise Product Identifier Type',
      packagingDescription: 'Product Packaging Description',
      netContentQuantity: 'Net Content Quantity',
      netContentText: 'Net Content Text',

      unit: 'Unit',
      quantity: 'Quantity',

      packaging: 'Packaging Information'
    };
  }
}
