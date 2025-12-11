import {Observable, of} from 'rxjs';
import {SlepSite} from '../../models/slep-site';

export class SiteManagementApiMockService {
  public isSlepAccessGranted: boolean = false;
  public fdaLotStatusList: Array<any> = [];

  constructor() {
  }

  public getInventoryServiceAgencyList(): Observable<Array<string>> {
    return of([
      'CDC',
      'FBI'
    ]);
  }

  public getDoDAACList(serviceAgencies: Array<string>, dodaacIds: Array<string>, isActive: Array<boolean>, isLogicoleInventory?: boolean): Observable<SlepSite[]> {
    return of([{
      dodaacId: 'BOPNCR',
      dodaacName: 'FBOP NORTH CENTRAL REGIONAL OFFICE, HEALTH SERVICES',
      isActive: true,
      customerId: 'BOP',
      attnToName: 'HEALTH SERVICES DIVISION (STOCKPILE SLEP LABELS)',
      attnToPhoneNum: 'N/A',
      attnToEmail: 'example@mail.mil',
      attnToAddress: '400 STATE AVENUE, TOWER II SUITE 800, KANSAS CITY, KS66101-',
      updatedDate: '01/01/2000',
      updatedBy: 'JMARDM_INV.SLEP_DODAAC',
      isLogicoleInventory: true
    }]);
  }

  public addSite(slepSite: SlepSite): Observable<any> {
    return of(0);
  }

  public editLotNumber(slepSite: SlepSite): Observable<any> {
    return of(0);
  }
}
