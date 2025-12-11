import {Observable, of} from 'rxjs';
import {SlepLot} from '../../models/slep-lot';
import {Metadata} from '../../../../models/metadata.model';

export class LotManagementApiMockService {
  public isSlepAccessGranted: boolean = false;
  public fdaLotStatusList: Array<any> = [];

  constructor() {
  }

  public getLotNumberList(includeAction: boolean, lotStatuses: Array<string>, lotStatusesMethod: string, origExpDate: Array<string>, origExpDateMethod: string): Observable<{ addedDodaacId: string; recentProjectId: string; approvedBy: string; lotNum: string; nsn: string; ndc: string; origExpDate: string;
    expDate: string; manufacturer: string; approvedDate: number; nomenclature: string; createdDate: string; createdBy: string; action: string[]; _metadata: Metadata; selected: boolean; status: string }[]> {
    return of([{
      action: [
        'View',
        'Edit'
      ],
      addedDodaacId: '153101',
      approvedBy: 'JOHN SMITH',
      approvedDate: 1118016000000,
      createdBy: 'SLEP ADMIN',
      createdDate: '06/16/1965',
      _metadata: new Metadata(),
      expDate: '02/28/1996',
      expDateFormatted: '02/28/1996',
      lotNum: '0364206305',
      status: 'TOO OLD TO TEST',
      manufacturer: 'HALSEY',
      ndc: '55555-1254-87',
      nomenclature: 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
      nsn: '6505-00-009-5063',
      origExpDate: '02/28/1996',
      origExpDateFormatted: '02/28/1996',
      newExpDateFormatted: '02/28/2029',
      fdaDecisionDateFormatted: '02/28/2001',
      recentProjectId: '',
      selected: false
    }]);
  }

  public getLotNumberDetails(nsn: string, lotNumber: string): Observable<SlepLot> {
    let lotNumberDetails;

    if (lotNumber === '0364206305') {
      lotNumberDetails = {
        createdBy: 'SLEP ADMIN',
        _metadata: new Metadata(),
        expDate: '02/29/1996',
        lotNum: '0364206305',
        status: 'TOO OLD TO TEST',
        manufacturer: 'HALSEY',
        ndc: '55555-1254-87',
        nomenclature: 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
        nsn: '6505-00-009-5063',
        origExpDate: '02/28/1996',
        addedDodaacId: '153101',
        selected: false
      };
    } else if (lotNumber === '852 Dt 0924') {
      lotNumberDetails = {
        createdBy: 'Stull, Diane',
        _metadata: new Metadata(),
        expDate: '05/31/2012',
        lotNum: '852 Dt 0924',
        status: 'NEW - PENDING FOR PRODUCT PHOTO',
        manufacturer: 'DENDREON',
        ndc: '55555-4444-33',
        nomenclature: 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
        nsn: '6505-00-009-5063',
        origExpDate: '02/29/1996',
        addedDodaacId: '153101',
        selected: false
      };
    } else {
      lotNumberDetails = {
        createdBy: 'Stull, Diane',
        _metadata: new Metadata(),
        expDate: '05/31/2012',
        lotNum: '852 Dt 0924',
        status: 'NEW - PENDING FOR PRODUCT PHOTO',
        manufacturer: 'DENDREON',
        ndc: '55555-4444-33',
        nomenclature: 'DOXYCYCLINE HYCLATE CAPSULES USP 100MG 500 CAPSULES PER BOTTLE',
        nsn: '6505-00-009-5063',
        origExpDate: '02/29/1996',
        addedDodaacId: '153101',
        selected: false
      };
    }

    return of(lotNumberDetails);
  }

  public addLotNumber(slepLot: SlepLot): Observable<any> {
    return of(0);
  }

  public editLotNumber(slepLot: SlepLot): Observable<any> {
    return of(0);
  }

  public updateLotNumbers(slepLots: SlepLot[]): Observable<any> {
    return of(0);
  }

  public approveRejectLotNumber(slepLot: SlepLot): Observable<any> {
    return of(0);
  }
}
