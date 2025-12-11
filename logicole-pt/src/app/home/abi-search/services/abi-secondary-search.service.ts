import {Injectable} from '@angular/core';
import {Product} from '@lc-app-models';

@Injectable()
export class AbiSecondarySearchService {

  public abiProduct: Product;
  public fields: Array<string>;

  constructor() {
  }

}
