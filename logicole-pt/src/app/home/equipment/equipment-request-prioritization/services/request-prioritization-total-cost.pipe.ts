import { Pipe, PipeTransform } from '@angular/core';
import {EquipmentRequestPrioritization} from '../models/equipment-request-prioritization.model';

@Pipe({
  name: 'prioritizationTotalCostPipe'
})
export class PrioritizationTotalCostPipe implements PipeTransform {

  public transform(list: EquipmentRequestPrioritization[]): any {
    let total = 0;
    for (const request of list){
      if (request.selected) {
        total += request.requestTotal;
      }
    }
    return total;
  }

}
