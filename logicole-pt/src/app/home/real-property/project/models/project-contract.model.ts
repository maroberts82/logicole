import {OrganizationCodeRef} from '../../models/organization-code-ref.model';
import {RealPropertyProjectFund} from '../../models/real-property-project-fund.model';

export class ProjectContract {
  public contractType: string = '';
  public contractNumber: string = '';
  public contractTitle: string = '';
  public callDoNumber: string = '';
  public fundingDocument: string = '';
  public contractor: string = '';
  public awardDate: Date;
  public duration: string = '';

  public awardFundList: RealPropertyProjectFund[] = [];

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;
  public selectedOrganizationCodeRef: OrganizationCodeRef;

  constructor(obj?: ProjectContract) {
    this.contractType = obj && obj.contractType || '';
    this.contractNumber = obj && obj.contractNumber || '';
    this.contractTitle = obj && obj.contractTitle || null;
    this.callDoNumber = obj && obj.callDoNumber || '';
    this.fundingDocument = obj && obj.fundingDocument || '';
    this.contractor = obj && obj.contractor || '';
    this.awardDate = obj && obj.awardDate || null;
    this.duration = obj && obj.duration || '';
    this.awardFundList = obj && obj.awardFundList ? obj.awardFundList.map(awardFund => new RealPropertyProjectFund(awardFund)) : [];

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.selectedOrganizationCodeRef = obj && obj.selectedOrganizationCodeRef || new OrganizationCodeRef();

  }
}
