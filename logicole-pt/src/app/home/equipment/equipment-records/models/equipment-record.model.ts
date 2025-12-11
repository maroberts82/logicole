import {Product} from '@lc-app-models';
export class EquipmentRecord {
  public selected: boolean;

  public _id: string = '';

  // used with orgID to uniquely identify an ER at an MTF
  // not displayed on GUI - used for DB lookup only
  public meId: string = '';

  // basic equipment record detail info - located above tabs
  public shortItemDescription: string = '';
  public equipmentStatus: string = '';
  public orgID: string = '';
  public mtfOrgID: string = '';
  public meEcnId: string = '';
  public deviceText: string = '';
  public deviceClassText: string = '';
  public itemId: string = '';

  // Main Tab
  public manufacturer: string = '';
  public equipmentManufacturer: string = '';
  public nameplateModel: string = '';
  public commonModel: string = '';
  public dmlesModifiedDate: Date;
  public acquisitionDate: Date;
  public acquisitionDateFormatForCsv: string = '';
  public acquisitionCost: number = 0;
  public totalAqcCost: number = 0;
  public devclfExpctnQty: string = '';
  public accessControlNumber: string = '';
  public commodityClass: string = '';
  public equipAccountingStatusCd: string = '';
  public meMfgSerialId: string = '';

  public equipmentType: string;
  public systemEcn: string;
  public systemType: string;

  public accountingStatus: string;
  public eiAccntblCd: string = '';
  public eiMaintReqrCd: string = '';
  public ownership: string;
  public condition: string;
  public accountingStatusDate: Date;

  public mtfOrgNM: string;
  public custOrgNM: string;
  public custodianName: string;
  public custodianPhone: string;
  public subCustodianName: string;
  public subCustodianPH: string;

  public assemblyOrgNM: string;
  public assmDescrDetail: string;
  public assmNumDetail: string;

  public rankGrade: string;

  // Location & Inventory Tab
  public isOnLoan: boolean = false;
  public equipmentReturnDate: Date;
  public loanReturnDate: Date;

  public eqpmtInvMthdTx: string = '';
  public eqptInvReasonTx: string = '';

  public sendToEhr: string = '';
  public ehrAddedDate: Date;
  public ehrDeletedDate: Date;
  public ehrModifiedDate: Date;
  public enterpriseProductIdentifier: string = '';
  public ehrPreviousEnterpriseProductIdentifier: string = '';
  public isEhrEnabled: boolean;

  // Approval/Acquisition Tab
  public equipmentRequestId: string = '';

  public sos: string = '';

  public duidTypeDesc: string = '';
  public duiiStatusDesc: string = '';

  // Maintenance Data Tab
  public maintActivityOrgNm: string = '';
  public rltDescTx: string = '';

  public ertReadinessCdAndText: string = '';
  public maintAssmntTyTx: string = '';
  public mel: number = 0;
  public mrlc: number = 0;

  public eiTmdeInd: string = '';
  public meDownStatusCd: string = '';

  // Network Tab
  public networkConnected: string = '';
  public networkConnectionType: string = '';

  // Notes
  public notes: Array<any> = [];

  public product: Array<Product> = [];

  public siteDodaac: string = '';
  public availableForService: boolean;
  public deleteInd: string = '';
  public errorRecord: boolean = false;

}
