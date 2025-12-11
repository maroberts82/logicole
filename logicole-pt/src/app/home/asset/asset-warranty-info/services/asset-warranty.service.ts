import {Injectable} from '@angular/core';
import {AssetWarrantyType} from '../enums/asset-warranty-type.enum';

@Injectable({
  providedIn: 'root'
})
export class AssetWarrantyService {

  public warrantyType: string = AssetWarrantyType.ALL;
  public daysRemainingCheck: number = 180;

  constructor() { }
}
