import {Injectable} from '@angular/core';
import {AbiProduct} from '../models/abi-product';

@Injectable()
export class AbiProductSelectionService {

  public products: Array<AbiProduct>;
  public paginationProducts: Array<AbiProduct>;
  public pageNumber: number;

  constructor() {
  }

}
