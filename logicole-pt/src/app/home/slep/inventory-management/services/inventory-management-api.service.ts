import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants, ContentConstants} from '@lc-constants/*';
import {DatePipe} from '@angular/common';
import {SlepSearchCriterion} from '../../models/slep-search-criterion';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';

@Injectable()
export class InventoryManagementApiService extends ApiService {

  private serviceName: string = 'InventoryManagementApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              public datePipe: DatePipe,
              private dmlesDatePipe: DmlesDatePipe,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getInventoryList(dodaacIds: Array<string>): Observable<Array<any>> {
    const searchCriteria: SlepSearchCriterion[] = [{
      propName: 'dodaacId',
      propValues: dodaacIds,
      method: 'in'
    }];

    return this.post(`inventory/getInventoryList`, {'searchCriteria': searchCriteria});
  }

  public getAddableLotNumbers(dodaacId: string, nsn: string, lotNumber: string): Observable<Array<any>> {
    return this.post(`inventory/getAddableLotNumbers?dodaacId=` + dodaacId + '&nsn=' + nsn + '&lotNumber=' + lotNumber, {});
  }
  public getAddableLotNumbersCount(dodaacId: string, nsn: string, lotNumber: string): Observable<any> {
    return this.post(`inventory/getAddableLotNumbersCount?dodaacId=` + dodaacId + '&nsn=' + nsn + '&lotNumber=' + lotNumber, {});
  }

  public editInventory(inventory: any): Observable<Response> {
    return this.post(`inventory/editInventory`, inventory);
  }

  public certifyInventory(dodaacId: string): Observable<Response> {
    return this.post(`inventory/certifyInventory?dodaacId=` + dodaacId, {});
  }

  public flattenInventoryData(data: Array<any>) {
    const result: any = [];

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

          const origExpDateSplit: Date = row.origExpDate ? row.origExpDate.split('/') : null;
          const origExpDateObj: Date = row.origExpDate ? new Date(origExpDateSplit[2], origExpDateSplit[0] - 1, origExpDateSplit[1]) : null;

          // Delete line below when date format has been fixed in BT
          row.origExpDate = row.origExpDate ? this.dmlesDatePipe.transform(row.origExpDate) : null;
          row.origExpDateFormatForCsv = row.origExpDate ? this.dmlesDatePipe.transform(row.origExpDate) : null;
          row.origExpDateFormatForFilter = row.origExpDate ? this.datePipe.transform(origExpDateObj, ContentConstants.FORMAT_DATE) : null;

          const expDateSplit: Date = row.expDate ? row.expDate.split('/') : null;
          const expDateObj: Date = row.expDate ? new Date(expDateSplit[2], expDateSplit[0] - 1, expDateSplit[1]) : null;

          // Delete line below when date format has been fixed in BT
          row.expDate = row.expDate ? this.dmlesDatePipe.transform(row.expDate) : null;
          row.expDateFormatForCsv = row.expDate ? this.dmlesDatePipe.transform(row.expDate) : null;
          row.expDateFormatForFilter = row.expDate ? this.datePipe.transform(expDateObj, ContentConstants.FORMAT_DATE) : null;

          const updatedDateObj: Date = lotData[j].updatedDate ? new Date(lotData[j].updatedDate) : null;

          // Delete line below when date format has been fixed in BT
          row.updatedDate = lotData[j].updatedDate ? this.dmlesDatePipe.transform(lotData[j].updatedDate) : null;
          row.updatedDateFormatForCsv = lotData[j].updatedDate ? this.dmlesDatePipe.transform(row.updatedDate) : null;
          row.updatedDateFormatForFilter = lotData[j].updatedDate ? this.datePipe.transform(updatedDateObj, ContentConstants.FORMAT_DATE) : null;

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

        const origExpDateSplit: Date = row.origExpDate ? row.origExpDate.split('/') : null;
        const origExpDateObj: Date = row.origExpDate ? new Date(origExpDateSplit[2], origExpDateSplit[0] - 1, origExpDateSplit[1]) : null;

        // Delete line below when date format has been fixed in BT
        row.origExpDate = row.origExpDate ? origExpDateObj.toISOString() : null;
        row.origExpDateFormatForFilter = row.origExpDate ? this.datePipe.transform(origExpDateObj, ContentConstants.FORMAT_DATE) : null;

        const expDateSplit: Date = row.expDate ? row.expDate.split('/') : null;
        const expDateObj: Date = row.expDate ? new Date(expDateSplit[2], expDateSplit[0] - 1, expDateSplit[1]) : null;

        // Delete line below when date format has been fixed in BT
        row.expDate = row.expDate ? expDateObj.toISOString() : null;
        row.expDateFormatForFilter = row.expDate ? this.datePipe.transform(expDateObj, ContentConstants.FORMAT_DATE) : null;

        result.push(row);
      }
    }

    return result;
  }
}
