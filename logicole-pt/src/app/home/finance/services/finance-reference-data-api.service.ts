import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';

import {ApiService} from '../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';

import {RefData} from '../models/ref-data.model';
import {LineOfAccountingTemplate} from '../models/line-of-accounting-template.model';
import {AccountingClassificationRef} from '../models/accounting-classification-ref.model';
import {CostCenterRef} from '../models/cost-center-ref.model';

@Injectable({
  providedIn: 'root'
})
export class FinanceReferenceDataApiService extends ApiService {
  private serviceName: string = 'FinanceReferenceDataApiService';
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FINANCE_REFERENCE_DATA_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getRefDataListByModule(module: string):  Observable<RefData[]> {
    return this.get(`getRefDataListByModule?module=` + module);
  }

  public getRefDataDetail<T>(collectionName: string, fundingSourceSubType?: string): Observable<T[]> {
    if (fundingSourceSubType) {
      fundingSourceSubType = fundingSourceSubType.toUpperCase().replace(' ', '_');
      return this.get(`getRefDataDetail?collectionName=${collectionName}&fundingSourceSubType=${fundingSourceSubType}`);
    }
    return this.get(`getRefDataDetail?collectionName=${collectionName}`);
  }

  public getRefDataListByCollectionName(name: string): Observable<RefData> {
    return this.get(`getRefDataListByCollectionName?name=${name}`);
  }

  public createReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return this.post(`createReferenceData?collectionName=${collectionName}`, referenceData);
  }

  public updateReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return this.post(`updateReferenceData?collectionName=${collectionName}`, referenceData);
  }

  public deleteReferenceData(collectionName: string, id: string): Observable<boolean> {
    return this.get(`deleteReferenceData?collectionName=${collectionName}&id=${id}`);
  }

  public getLineOfAccountingFromTemplate(financialSystemId: string, fundIdentificationCode: string, fiscalYear: string, acctClassCode: string): Observable<LineOfAccountingTemplate[]> {
    return this.get(`getLineOfAccountingFromTemplate?financialSystemId=${financialSystemId}&fundIdentificationCode=${fundIdentificationCode}&fiscalYear=${fiscalYear}&acctClassCode=${acctClassCode}`);
  }

  public getAccountingClassificationsFromTemplate(financialSystemId: string, fundIdentificationCode: string, fiscalYear: string): Observable<AccountingClassificationRef[]> {
    return this.get(`getAccountingClassificationsFromTemplate?financialSystemId=${financialSystemId}&fundIdentificationCode=${fundIdentificationCode}&fiscalYear=${fiscalYear}`);
  }

  public getCostCentersFromTemplate(financialSystemId: string, fundIdentificationCode: string, fiscalYear: string, accountingClassificationCode: string): Observable<CostCenterRef[]> {
    return this.get(`getCostCentersFromTemplate?financialSystemId=${financialSystemId}&fundIdentificationCode=${fundIdentificationCode}&fiscalYear=${fiscalYear}&accountingClassificationCode=${accountingClassificationCode}`);
  }
}
