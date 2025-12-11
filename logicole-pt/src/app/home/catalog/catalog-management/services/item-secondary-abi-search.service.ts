import {Injectable} from '@angular/core';
import {Item} from '../../models/item.model';

@Injectable()
export class ItemSecondaryAbiSearchService {

  public abiItem: Item;
  public fields: Array<string>;

  constructor() {
  }

}
