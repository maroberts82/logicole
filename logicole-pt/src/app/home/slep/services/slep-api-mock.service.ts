import {Observable, of} from 'rxjs';
import {SlepLotStatus} from '../models/slep-lot-status';
import {SlepCustomer} from '../models/slep-customer';
import {Metadata} from '../../../models/metadata.model';

export class SlepApiMockService {
  public serviceAgencyList: Array<any> = [];
  public lotStatusList: Array<any> = [];
  public fdaLotStatusList: Array<any> = [];

  public pendingStatuses: Array<string> = [
    'NEW - PENDING FOR PRODUCT PHOTO',
    'NEW LOT NUMBER, PENDING APPROVAL',
    'REJECTED - ADDITIONAL PHOTO REQUIRED FOR VERIFICATION'
  ];

  public oldStatuses: Array<string> = [
    'FDA DOES NOT TEST',
    'TOO OLD TO TEST'
  ];

  constructor() {
  }

  public getStaticSlepDataLists(): void {
    this.getServiceAgencyList().subscribe(result => {
      this.serviceAgencyList = [];
      for (let i = 0; i < result.length; i++) {
        this.serviceAgencyList.push(result[i].customerId);
      }
    });

    this.getLotStatusList().subscribe(result => {
      this.lotStatusList = result;
    });

    this.getFdaLotStatusList().subscribe(result => {
      this.fdaLotStatusList = result;
    });
  }

  public getUser(): Observable<any> {
    const appUserProfile = {
      createdBy: 'Winfrey, Oprah',
      createdByID: '5b3241c6b9749a7dd22aaf43',
      _metadata: new Metadata(),
      email: 'oprah.g.winfrey.ctr@mail.mil',
      firstName: 'Oprah',
      id: '5b4ddf7fb9749a0e51e969f2',
      lastLoginDate: 1538412605722,
      lastName: 'Winfrey',
      phoneNumber: '301-619-1234',
      reasonForAccess: 'Development',
      slepRoleId: '5b033f872166030c9647f9d1',
      slepRoleName: 'SLEP DOD Program Manager'
    };

    const slepUserProfile = {
      appUserProfileRefId: '5b508665b9749a0e51d2527b',
      customer: 'ARMY',
      dodaacs: [
        {
          dodaacId: '753239',
          dodaacName: 'TESTING'
        }
      ],
      isActive: false,
      updatedBy: 'Winfrey, Oprah',
      updatedDate: 1532697874043
    };

    const userProfile = {
      appUserProfile: appUserProfile,
      slepUserProfile: slepUserProfile
    };

    return of(userProfile);
  }


  public getServiceAgencyList(isDod?: boolean): Observable<SlepCustomer[]> {
    return of([
      {
        customerId: 'AIR FORCE',
        isDod: true,
        updatedDate: '01/01/2000',
        updatedBy: 'JMARDM_INV.SLEP_DODAAC',
      }
    ]);
  }

  public getManufacturerList(): Observable<Array<string>> {
    return of([
      'DENDREON',
      'DEPOMED, INC.',
      'DERMIK LABORATORIES',
      'DANCO LABORATORIES',
      'DAIICHI SANKYO AND LILLY'
    ]);
  }

  public addManufacturer(manufacturerName: string): Observable<any> {
    return of(0);
  }

  public getLotStatusList(): Observable<SlepLotStatus[]> {
    return of([
      {
        statusCode: 2,
        statusDescription: 'ELIGIBLE FOR TESTING'
      },
      {
        statusCode: 10,
        statusDescription: 'FAILED TESTING - RETURN FOR CREDIT OR DESTROY',
        isFdaLotStatus: true
      },
      {
        statusCode: 12,
        statusDescription: 'FDA DOES NOT TEST'
      },
      {
        statusCode: 0,
        statusDescription: 'NEW - PENDING FOR PRODUCT PHOTO'
      },
      {
        statusCode: 17,
        statusDescription: 'NEW LOT NUMBER, DISAPPROVED'
      },
      {
        statusCode: 1,
        statusDescription: 'NEW LOT NUMBER, PENDING APPROVAL'
      },
      {
        statusCode: 7,
        statusDescription: 'NOT ENOUGH INV (LESS THAN $10K) TO TEST. BUDGET TO REPLACE'
      },
      {
        statusCode: 15,
        statusDescription: 'READY FOR TEST - SAMPLE ASSIGNED TO DODAAC'
      },
      {
        statusCode: 13,
        statusDescription: 'READY FOR TEST - SAMPLE RECEIVED'
      },
      {
        statusCode: 14,
        statusDescription: 'READY FOR TEST - SAMPLE REQUESTED'
      },
      {
        statusCode: 16,
        statusDescription: 'READY FOR TEST - SAMPLE SENT TO FDA'
      },
      {
        statusCode: 9,
        statusDescription: 'RECALLED BY FDA - RETURN/DISPOSE OF ACCORDING TO LOCAL POLICY'
      },
      {
        statusCode: 11,
        statusDescription: 'REJECTED - ADDITIONAL PHOTO REQUIRED FOR VERIFICATION'
      },
      {
        statusCode: 4,
        statusDescription: 'TESTED - EXTENDED',
        isFdaLotStatus: true
      },
      {
        statusCode: 5,
        statusDescription: 'TESTED - EXTENDED - FINAL. BUDGET TO REPLACE',
        isFdaLotStatus: true
      },
      {
        statusCode: 6,
        statusDescription: 'TESTED - NOT EXTENDED',
        isFdaLotStatus: true
      },
      {
        statusCode: 3,
        statusDescription: 'TESTING',
        isFdaLotStatus: true
      },
      {
        statusCode: 8,
        statusDescription: 'TOO OLD TO TEST'
      }
    ]);
  }

  public getFdaLotStatusList(): Observable<SlepLotStatus[]> {
    return of([
      {
        statusCode: 10,
        statusDescription: 'FAILED TESTING - RETURN FOR CREDIT OR DESTROY',
        isFdaLotStatus: true
      },
      {
        statusCode: 4,
        statusDescription: 'TESTED - EXTENDED',
        isFdaLotStatus: true
      },
      {
        statusCode: 5,
        statusDescription: 'TESTED - EXTENDED - FINAL. BUDGET TO REPLACE',
        isFdaLotStatus: true
      },
      {
        statusCode: 6,
        statusDescription: 'TESTED - NOT EXTENDED',
        isFdaLotStatus: true
      },
      {
        statusCode: 3,
        statusDescription: 'TESTING',
        isFdaLotStatus: true
      }
    ]);
  }

  public getPackageUnitList(): Observable<Array<any>> {
    return of([
      {
        ansiPackUnit: 'WP',
        dodPackUnit: 'DW',
        packText: 'Pennyweight',
        inUse: false
      }
    ]);
  }
}
