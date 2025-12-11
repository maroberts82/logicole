import {Observable, of} from 'rxjs';
import {DatePipe} from '@angular/common';

export class InventoryManagementApiMockService {

  constructor() {
  }

  public getInventoryList(dodaacIds: Array<string>): Observable<Array<any>> {
    const inventoryList: Array<any> = [];

    if (dodaacIds.length === 0 || dodaacIds.indexOf('153101') > -1) {
      inventoryList.push({
        'updatedDate': 1539191350716,
        'dodaacId': '153101',
        'lotNumbers': [{
          'lotNumberInfo': {
            'lotNum': '9000083',
            'nsn': '6505-01-080-1986',
            'nomenclature': 'PRALIDOXINE CHLORIDE USP POWDER 1 GRAM 20ML VIAL FOR INJECTION 6S',
            'manufacturer': 'ESI-BAXTER',
            'origExpDate': '01/31/2010'
          }, 'unitOfIssueCode': 'BX', 'unitOfIssueQty': 6, 'ohQuantity': 31, 'updatedDate': 1537562601105,
        }, {
          'lotNumberInfo': {
            'lotNum': '0M1250',
            'ndc': '11704-0777-01',
            'nsn': '6505-01-362-7427',
            'nomenclature': 'ANTIDOTE TREATMENT NERVE AGENT AUTO INJECTOR DUAL-CHAMBER (ATNAA)',
            'manufacturer': 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
            'origExpDate': '03/31/2014'
          }, 'unitOfIssueCode': 'EA', 'unitOfIssueQty': 1, 'ohQuantity': 80, 'comment': 'APG', 'updatedDate': 1526947200000
        }, {
          'lotNumberInfo': {
            'lotNum': '0M1661',
            'nsn': '6505-01-362-7427',
            'nomenclature': 'ANTIDOTE TREATMENT NERVE AGENT AUTO INJECTOR DUAL-CHAMBER (ATNAA)',
            'manufacturer': 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
            'origExpDate': '09/30/2014'
          }, 'unitOfIssueCode': 'EA', 'unitOfIssueQty': 1, 'ohQuantity': 258, 'comment': 'APG', 'updatedDate': 1526947200000,
        }, {
          'lotNumberInfo': {
            'lotNum': '018095',
            'ndc': '58060-0002-01',
            'nsn': '6505-01-517-5214',
            'nomenclature': 'PRUSSIAN BLUE CAPSULES 500 MG 30 TABLETS PER BOTTLE',
            'manufacturer': 'HEYLTEX CORPORATION',
            'origExpDate': '09/30/2008'
          }, 'unitOfIssueCode': 'BT', 'unitOfIssueQty': 30, 'ohQuantity': 10, 'updatedDate': 1539191349397
        }]
      });
    }

    if (dodaacIds.length === 0 || dodaacIds.indexOf('192206') > -1) {
      inventoryList.push({
        'updatedDate': 1539193659958,
        'certifiedDate': 1536081716342,
        'dodaacId': '192206',
        'lotNumbers': [{
          'lotNumberInfo': {
            'lotNum': '08A65135A50',
            'ndc': '65156-0527-50',
            'nsn': '6505-00-009-5063',
            'nomenclature': 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
            'manufacturer': 'AMNEAL PHARMACEUTICALS',
            'origExpDate': '05/31/2012'
          }, 'unitOfIssueCode': 'BT', 'unitOfIssueQty': 500, 'ohQuantity': 50, 'updatedDate': 1536082353290
        }, {
          'lotNumberInfo': {
            'lotNum': '103009B',
            'ndc': '00591-5440-05',
            'nsn': '6505-00-009-5063',
            'nomenclature': 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
            'manufacturer': 'WATSON LABORATORIES INC',
            'origExpDate': '05/31/2010'
          }, 'unitOfIssueCode': 'BT', 'unitOfIssueQty': 500, 'ohQuantity': 26, 'updatedDate': 1536082353290
        }]
      });
    }

    return of(inventoryList);
  }

  public getAddableLotNumbers(dodaacId: string): Observable<Array<any>> {
    let addableLotList: Array<any> = [];

    if (dodaacId === '153101') {
      addableLotList = [{
        'nsn': '6505-01-274-0951',
        'nomenclature': 'DIAZEPAM 5MG/ML 2ML AUTOINJECTOR C-IV',
        'lotNum': '9D1675',
        'manufacturer': 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
        'unitOfIssueCode': 'EA',
        'unitOfIssueQty': 1,
        'ndc': '11704-0600-01',
        'origExpDate': '07/31/2014'
      }];
    }

    if (dodaacId === '192206') {
      addableLotList = [{
        'nsn': '6505-01-274-0951',
        'nomenclature': 'DIAZEPAM 5MG/ML 2ML AUTOINJECTOR C-IV',
        'lotNum': '9D1675',
        'manufacturer': 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
        'unitOfIssueCode': 'EA',
        'unitOfIssueQty': 1,
        'ndc': '11704-0600-01',
        'origExpDate': '07/31/2014'
      }, {
        'nsn': '6505-01-348-2465',
        'nomenclature': 'PRIMAQUINE PHOSPHATE TABLETS USP 15MG 100 TABLETS PER BOTTLE',
        'lotNum': '8066134',
        'manufacturer': 'SANOFI AVENTIS',
        'unitOfIssueCode': 'BT',
        'unitOfIssueQty': 1000,
        'ndc': '00024-1596-01',
        'origExpDate': '02/29/2016'
      }];
    }

    return of(addableLotList);
  }

  public getAddableLotNumbersCount(dodaacId: string, nsn: string, lotNumber: string): Observable<any> {
    let addableLotListCount: any = 0;

    if (dodaacId === '153101') {
      addableLotListCount = [{
        'nsn': '6505-01-274-0951',
        'nomenclature': 'DIAZEPAM 5MG/ML 2ML AUTOINJECTOR C-IV',
        'lotNum': '9D1675',
        'manufacturer': 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
        'unitOfIssueCode': 'EA',
        'unitOfIssueQty': 1,
        'ndc': '11704-0600-01',
        'origExpDate': '07/31/2014'
      }];
    }

    if (dodaacId === '192206') {
      addableLotListCount = [{
        'nsn': '6505-01-274-0951',
        'nomenclature': 'DIAZEPAM 5MG/ML 2ML AUTOINJECTOR C-IV',
        'lotNum': '9D1675',
        'manufacturer': 'MERIDIAN MEDICAL TECHNOLOGIES, INC',
        'unitOfIssueCode': 'EA',
        'unitOfIssueQty': 1,
        'ndc': '11704-0600-01',
        'origExpDate': '07/31/2014'
      }, {
        'nsn': '6505-01-348-2465',
        'nomenclature': 'PRIMAQUINE PHOSPHATE TABLETS USP 15MG 100 TABLETS PER BOTTLE',
        'lotNum': '8066134',
        'manufacturer': 'SANOFI AVENTIS',
        'unitOfIssueCode': 'BT',
        'unitOfIssueQty': 1000,
        'ndc': '00024-1596-01',
        'origExpDate': '02/29/2016'
      }];
    }

    return of(addableLotListCount);
  }

  public editInventory(inventory: any): Observable<any> {
    return of(0);
  }

  public certifyInventory(dodaacId: string): Observable<any> {
    return of(0);
  }

  public flattenInventoryData(data: Array<any>) {
    const result: any = [];
    const datePipe = new DatePipe('en-US');

    for (let i = 0; i < data.length; i++) {
      const lotData: any = data[i].lotNumbers;

      if (lotData) {
        for (let j = 0; j < lotData.length; j++) {
          const row: any = lotData[j].lotNumberInfo;
          row.dodaacId = data[i].dodaacId;
          row.ohQuantity = lotData[j].ohQuantity;
          row.unitOfIssueCode = lotData[j].unitOfIssueCode;
          row.unitOfIssueQty = lotData[j].unitOfIssueQty;
          row.comment = lotData[j].comment ? lotData[j].comment : '';
          row.updatedDate = datePipe.transform(lotData[j].updatedDate, 'MM/dd/yyyy');

          result.push(row);
        }
      }
    }

    return result;
  }

  public unflattenInventoryData(dodaacId: string, data: Array<any>) {
    const result: any = {
      'dodaacId': dodaacId,
      'lotNumbers': []
    };

    for (let i = 0; i < data.length; i++) {
      result.lotNumbers.push({
        'lotNumberInfo': {
          'nsn': data[i].nsn,
          'lotNum': data[i].lotNum
        },
        'ohQuantity': data[i].ohQuantity,
        'comment': data[i].comment ? data[i].comment : null
      });
    }

    return result;
  }

  public flattenAddableLotNumbersData(data: Array<any>) {
    const result: any = [];
    for (let i = 0; i < data.length; i++){
      const lotData: any = data[i];

      if (lotData){
        const row: any = lotData.lotNumberInfo;
        row.unitOfIssueCode = lotData.unitOfIssueCode;
        row.unitOfIssueQty = lotData.unitOfIssueQty;
        row.unitPrice = lotData.unitPrice;
        result.push(row);
      }
    }

    return result;
  }
}
