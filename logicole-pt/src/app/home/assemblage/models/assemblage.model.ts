import {OrganizationRef} from '@lc-app-models';
import {AuthoritativeSourceRef} from '../../asset/data-management/models/authoritative-source-ref';
import {AuthoritativeAssemblageRef} from './authoritative-assemblage-ref.model';
import {EquipmentReportingCodeRef} from './equipment-reporting-code-ref.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';
import {Metadata} from '../../../models/metadata.model';
import {AssociatedOrganizationRef} from './associated-organization-ref.model';
import {ChangeLog} from './change-log.model';
import {Inventory} from './inventory.model';
import {AssemblageFinanceData} from './assemblage-finance-data.model';

export class Assemblage {
  public id: string = '';
  public legacyDbId = '';
  public externalReferenceNumber: number;
  public description: string;
  public identifier: string;
  public increment: string;
  public type: string;
  public buildControlNumber: string;
  public stockNumber: string;
  public subAssemblage: string;
  public authoritativeSourceRef: AuthoritativeSourceRef;
  public managedByNodeRef: OrganizationRef;
  public customerNodeRef: OrganizationRef;
  public authoritativeAssemblageRef: AuthoritativeAssemblageRef;
  public instance: string;
  public assemblage: string;
  public operationalStatus: string;
  public equipmentReportingCodeRef: EquipmentReportingCodeRef;
  public scope: string;
  public customer: string;
  public expenseCenter: FundingNodeRef;
  public projectCode: string;
  public transOrgId: string;
  public reportToJmar: string;
  public warehouseLocation: string;
  public numberRequired: string;
  public managed: string;
  public publishedDate: Date;
  public updateDate: Date;
  public _metadata: Metadata;
  public associatedOrganizationRef: AssociatedOrganizationRef;
  public displayAssociatedOrganization: string;
  public updatedBy: string;
  public selected: boolean;
  public outOfDateFlag: boolean;
  public allowanceStandardManager: string;
  public unitTypeCode: string;
  public pilotUnitOrganizationRef: OrganizationRef;
  public levelOfCare: string;
  public manpowerAndEquipmentForcePackaging: string;
  public itemCount: string;
  public criticalItemsCount: string;
  public changeLog: ChangeLog[] = [];
  public inventory: Inventory;
  public financeData: AssemblageFinanceData;

  // PT only
  public isEditing;
  public hasFunding;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.legacyDbId = obj && obj.legacyDbId || '';
    this.externalReferenceNumber = obj && obj.externalReferenceNumber || '';
    this.identifier = obj && obj.identifier || '';
    this.increment = obj && obj.increment || '';
    this.description = obj && obj.description || '';
    this.type = obj && obj.type || '';
    this.buildControlNumber = obj && obj.buildControlNumber || '';
    this.stockNumber = obj && obj.stockNumber || '';
    this.subAssemblage = obj && obj.subAssemblage || '';
    this.authoritativeSourceRef = obj && obj.authoritativeAssemblageRef || new AuthoritativeSourceRef();
    this.managedByNodeRef = (obj && obj.managedByNodeRef ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef());
    this.customerNodeRef = (obj && obj.customerNodeRef ? new OrganizationRef(obj.customerNodeRef) : new OrganizationRef());
    this.authoritativeAssemblageRef = obj && obj.authoritativeAssemblageRef || new AuthoritativeAssemblageRef();
    this.instance = obj && obj.instance || '';
    this.assemblage = obj && obj.assemblage || '';
    this.operationalStatus = obj && obj.operationalStatus || '';
    this.equipmentReportingCodeRef = obj && obj.equipmentReportingCodeRef || new EquipmentReportingCodeRef();
    this.scope = obj && obj.scope || '';
    this.customer = obj && obj.customer || '';
    this.expenseCenter = obj && obj.expenseCenter || new FundingNodeRef();
    this.projectCode = obj && obj.projectCode || '';
    this.transOrgId = obj && obj.transOrgId || '';
    this.reportToJmar = obj && obj.reportToJmar || '';
    this.warehouseLocation = obj && obj.warehouseLocation || '';
    this.numberRequired = obj && obj.numberRequired || '';
    this.managed = obj && obj.managed || '';
    this.publishedDate = obj && obj.publishedDate || null;
    this.updateDate = obj && obj.updateDate || null;
    this._metadata = obj && obj._metadata || new Metadata();
    this.associatedOrganizationRef = obj && obj.associatedOrganizationRef || new AssociatedOrganizationRef();
    this.displayAssociatedOrganization = obj && obj.displayAssociatedOrganization || '';
    this.updatedBy = obj && obj.updatedBy || '';
    this.selected = obj && obj.selected || '';
    this.outOfDateFlag = obj && obj.outOfDateFlag || false;
    this.allowanceStandardManager = obj && obj.allowanceStandardManager || '';
    this.unitTypeCode = obj && obj.unitTypeCode || '';
    this.pilotUnitOrganizationRef = (obj && obj.pilotUnitOrganizationRef ? new OrganizationRef(obj.pilotUnitOrganizationRef) : new OrganizationRef());
    this.levelOfCare = obj && obj.levelOfCare || '';
    this.manpowerAndEquipmentForcePackaging = obj && obj.manpowerAndEquipmentForcePackaging || '';
    this.itemCount = obj && obj.itemCount || '';
    this.criticalItemsCount = obj && obj.criticalItemsCount || '';
    this.inventory = obj && obj.inventory || new Inventory();
    this.financeData = obj && obj.financeData || new AssemblageFinanceData();
    this.isEditing = obj && obj.isEditing || false;
    this.hasFunding = obj && obj.hasFunding || false;

    if (obj && obj.changeLog) {
      this.changeLog = [];
      for (let i = 0; i < obj.changeLog.length; i++) {
        this.changeLog.push(obj.changeLog[i]);
      }
    } else {
      this.changeLog = [];
    }
  }
}
