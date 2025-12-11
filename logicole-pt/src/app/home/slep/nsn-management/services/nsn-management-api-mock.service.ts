import {Observable, of} from 'rxjs';
import {SlepNsn} from '../../models/slep-nsn';

export class NsnManagementApiMockService {
  public isSlepAccessGranted: boolean = false;
  public fdaLotStatusList: Array<any> = [];

  constructor() {
  }

  public getNsnList(nsnList: Array<string>, nsnStatus: Array<string>): Observable<SlepNsn[]> {
    return of([
      {
        nsn: '6505-00-100-9985',
        searchNsn: '6505001009985',
        nomenclature: 'ASPIRIN TABLETS USP 0.324GM 100S',
        unitOfIssueCode: 'N/A',
        unitOfIssueQty: 0,
        unitPrice: 0,
        nsnStatus: 'ACTIVE',
        comment: 'SLEP - INELIGIBLE NSN',
        updatedDate: '01/01/2000',
        updatedBy: 'JMARDM_INV.SLEP_CATALOG'

      }
    ]);
  }

  public addNsn(nsn: SlepNsn): Observable<any> {
    return of(0);
  }

  public editNsn(nsn: SlepNsn): Observable<any> {
    return of(0);
  }
}
