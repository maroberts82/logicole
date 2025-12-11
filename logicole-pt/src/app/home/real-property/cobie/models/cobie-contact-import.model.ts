import {COBieImportBase} from './cobie-import-base.model';

export class COBieContactImport extends COBieImportBase {
  public orgEmail: string = '';
  public cobieCategoryRole: string = '';
  public organizationName: string = '';
  public phoneNumber: string = '';
  public division: string = '';
  public organizationCode: string = '';
  public pocFirstName: string = '';
  public pocLastName: string = '';
  public streetAddressLine1: string = '';
  public streetAddressLine2: string = '';
  public city: string = '';
  public state: string = '';
  public zipCode: string = '';
  public country: string = '';
  public faxNumber: string = '';
  public unitIdCode: string = '';
  public dmisCode: string = '';
  public organizationTypeName: string = '';

  constructor(obj?: COBieContactImport) {
    super(obj);
    this.orgEmail = obj && obj.orgEmail || '';
    this.cobieCategoryRole = obj && obj.cobieCategoryRole || '';
    this.organizationName = obj && obj.organizationName || '';
    this.phoneNumber = obj && obj.phoneNumber || '';
    this.division = obj && obj.division || '';
    this.organizationCode = obj && obj.organizationCode || '';
    this.pocFirstName = obj && obj.pocFirstName || '';
    this.pocLastName = obj && obj.pocLastName || '';
    this.streetAddressLine1 = obj && obj.streetAddressLine1 || '';
    this.streetAddressLine2 = obj && obj.streetAddressLine2 || '';
    this.city = obj && obj.city || '';
    this.state = obj && obj.state || '';
    this.zipCode = obj && obj.zipCode || '';
    this.country = obj && obj.country || '';
    this.faxNumber = obj && obj.faxNumber || '';
    this.unitIdCode = obj && obj.unitIdCode || '';
    this.dmisCode = obj && obj.dmisCode || '';
    this.organizationTypeName = obj && obj.organizationTypeName || '';
  }
}
