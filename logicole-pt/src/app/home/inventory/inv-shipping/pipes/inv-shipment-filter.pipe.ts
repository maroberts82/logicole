import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'invShipmentFilterPipe',
  pure: false
})
export class InvShipmentFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(shipment => {
      let found = false;
      if (shipment.trackingNumber && shipment.trackingNumber.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (shipment.shipperName && shipment.shipperName.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (shipment.shipDesc && shipment.shipDesc.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (shipment.shipTo && shipment.shipTo.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (shipment.shipType && shipment.shipType.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
