import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ApprovalComponent} from './approval.component';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {NO_ERRORS_SCHEMA} from '@angular/core';


describe('ApprovalComponent', () => {
  let component: ApprovalComponent;
  let fixture: ComponentFixture<ApprovalComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        PipesModule.forRoot(),
      ],
      declarations: [
        ApprovalComponent
      ],
      providers: [LoggerService],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ApprovalComponent);
    component = fixture.componentInstance;
    component.currentEquipmentRecord = new EquipmentRecord();
    // component.currentEquipmentRecord = {
    //   selected: false,
    //   _id: '',
    //   meId: '',
    //   shortItemDesc: 'short item description',
    //   longItemDesc: 'long item description long item descr',
    //   equipmentStatus: 'equipment status',
    //   orgID: 'org id',
    //   mtfOrgID: '',
    //   ecn: '1234',
    //   ehrPreviousEnterpriseProductIdentifier: '',
    //   ehrAddedDate: null,
    //   ehrDeletedDate: null,
    //   ehrLastUpdate: null,
    //   ehrModifiedDate: null,
    //   isEhrEnabled: null,
    //   nomenclature: 'nomenclature',
    //   itemId: 'item id',
    //   deviceClass: 'device class',
    //   manufacturer: 'manufacturer',
    //   nameplateModel: 'nameplate model',
    //   commonModel: 'common model',
    //   manufacturerSerialNumber: 'manufacturer serial #',
    //   acquisitionDate: new Date(),
    //   acquisitionDateFormatForCsv: '',
    //   acquisitionCost: 12345.2,
    //   devclfExpctnQty: 'life expectancy',
    //   accessControlNumber: 'asset control #',
    //   acquisitionCommodityClass: 'acquisition commodity class',
    //   equipmentType: 'equipment type',
    //   systemEcn: 'system ecn',
    //   accountingStatus: 'accounting status',
    //   isAccountableEquipment: true,
    //   isMaintenanceRequired: false,
    //   ownership: 'ownership',
    //   condition: 'condition',
    //   accountingStatusDate: new Date(),
    //   organization: 'organization',
    //   customerName: 'customer name',
    //   customerId: 'customer id',
    //   custodianName: 'custodian name',
    //   custodianPhone: 'custodian phone',
    //   subcustodianName: 'sub custodian name',
    //   subcustodianPhone: 'sub custodian phone',
    //   assemblageOrganization: 'assemblage org',
    //   assemblageDescription: 'assemblage descr',
    //   assemblageNumber: 'assemblage #',
    //   isOnLoan: false,
    //   loanReturnDate: new Date(),
    //   equipmentReturnDate: new Date(),
    //   building: 'building',
    //   floor: 'floor',
    //   room: 'room',
    //   equipmentLocation: 'equipment location',
    //   temporaryLocation: 'temporary location',
    //   locationId: 'location id',
    //   rfLocation: 'rf location',
    //   rfDate: new Date(),
    //   subLocation: 'sub location',
    //   pmiStatus: 'pmi status',
    //   scannedBy: 'scanned by',
    //   lastInventoryDate: new Date(),
    //   inventoryPerformedBy: 'inventory performed by',
    //   inventoryLocation: 'inventory location',
    //   inventoryEntryMethod: 'inventory entry method',
    //   inventoryReason: 'inventory reason',
    //   sentToEhr: false,
    //   ehrLastUpdatedBy: 'ehr last updated by',
    //   approvalReference: 'approval ref',
    //   acquisitionSpeciality: 'acquisition speciality',
    //       equipmentRequestId: 'replacementRequestNumber',
    //   transactionReason: 'transactionReason',
    //   sourceOfSupply: 'sourceOfSupply',
    //   contractNumber: 'contractNumber',
    //   documentNumber: 'documentNumber',
    //   receivedFromDocumentNumber: 'receivedFromDocumentNumber',
    //   installationDate: new Date(),
    //   warrantyBeginDate: new Date(),
    //   warrantyEndDateLabor: new Date(),
    //   warrantyEndDateParts: new Date(),
    //   accumulatedDepreciation: 0.00,
    //   cfoAssetClassification: 'cfoAssetClassification',
    //   acquisitionFundCode: 'acquisitionFundCode',
    //   iuid: 'iuid',
    //   uiiType: 'uiiType',
    //   uiiStatus: 'uiiStatus',
    //   uiiStatusDate: new Date(),
    //   isUiiLabelAffixed: false,
    //   userName: 'userName',
    //   uiiAffixedDate: new Date(),
    //   maintenanceActivity: 'maintenanceActivity',
    //   scheduledTeam: 'scheduledTeam',
    //   unscheduledTeam: 'unscheduledTeam',
    //   otherGovernmentAgency: 'otherGovernmentAgency',
    //   contractor: 'contractor',
    //   siteId: 'siteId',
    //   firmwareNumber: 'firmwareNumber',
    //   riskLevel: 'riskLevel',
    //   schedulingFactor: 'schedulingFactor',
    //   equipmentReadinessCode: 'equipmentReadinessCode',
    //   maintenanceAssessment: 'maintenanceAssessment',
    //   operationalStatus: 'operationalStatus',
    //   procedureNumber: 'procedureNumber',
    //   outstandingWorkOrders: 12345.2,
    //   modifications: 12345.2,
    //   maximumExpenditureLimit: 12345.2,
    //   maximumRepairLimitCumulative: 12345.2,
    //   dateLastServiced: new Date(),
    //   containsPatientData: false,
    //   clinicalAlarmIndicator: false,
    //   lifeSafety: false,
    //   suspendScheduledWorkOrders: false,
    //   tmde: false,
    //   downStatus: false,
    //   suspendReason: 'suspendReason',
    //   maintenancePlan: [],
    //   totalSystemAcquisitionCost: 12345.2,
    //   totalDownTime: 12345.2,
    //   totalMaintenanceUnscheduledWorkOrders: 12345.2,
    //   totalOrganizationalCosts: {
    //     'partsCost': 0,
    //     'unscheduledTime': 0,
    //     'unscheduledLaborCost': 0,
    //     'scheduledTime': 0,
    //     'scheduledLaborCost': 0,
    //     'totalCost': 0
    //   },
    //   totalContractCosts: {
    //     'partsCost': 0,
    //     'unscheduledTime': 0,
    //     'unscheduledLaborCost': 0,
    //     'scheduledTime': 0,
    //     'scheduledLaborCost': 0,
    //     'totalCost': 0
    //   },
    //   components: [
    //     {
    //       ecn: '123',
    //       itemId: 'asdf',
    //       nomenclature: 'nom',
    //       manufacturer: 'man',
    //       manufacturerSerialNumber: 'msn',
    //       nameplateModel: 'nm',
    //       commonModel: 'cm',
    //       acquisitionCost: 11111
    //     },
    //     {
    //       ecn: '123',
    //       itemId: 'asdf',
    //       nomenclature: 'nom',
    //       manufacturer: 'man',
    //       manufacturerSerialNumber: 'msn',
    //       nameplateModel: 'nm',
    //       commonModel: 'cm',
    //       acquisitionCost: 11111
    //     },
    //     {
    //       ecn: '123',
    //       itemId: 'asdf',
    //       nomenclature: 'nom',
    //       manufacturer: 'man',
    //       manufacturerSerialNumber: 'msn',
    //       nameplateModel: 'nm',
    //       commonModel: 'cm',
    //       acquisitionCost: 11111
    //     },
    //     {
    //       ecn: '123',
    //       itemId: 'asdf',
    //       nomenclature: 'nom',
    //       manufacturer: 'man',
    //       manufacturerSerialNumber: 'msn',
    //       nameplateModel: 'nm',
    //       commonModel: 'cm',
    //       acquisitionCost: 11111
    //     },
    //     {
    //       ecn: '123',
    //       itemId: 'asdf',
    //       nomenclature: 'nom',
    //       manufacturer: 'man',
    //       manufacturerSerialNumber: 'msn',
    //       nameplateModel: 'nm',
    //       commonModel: 'cm',
    //       acquisitionCost: 11111
    //     },
    //     {
    //       ecn: '123',
    //       itemId: 'asdf',
    //       nomenclature: 'nom',
    //       manufacturer: 'man',
    //       manufacturerSerialNumber: 'msn',
    //       nameplateModel: 'nm',
    //       commonModel: 'cm',
    //       acquisitionCost: 11111
    //     },
    //   ],
    //   software: [],
    //   nwApplicationEntityTitle: 'nwApplicationEntityTitle',
    //   nwConnectedToLan: false,
    //   nwConnectionType: 'nwConnectionType',
    //   nwDateAtoExpires: new Date(),
    //   nwDateAtoIssued: new Date(),
    //   nwIpv4Address: 'nwIpv4Address',
    //   nwIpv4Address2: 'nwIpv4Address2',
    //   nwIpv6Address: 'nwIpv6Address',
    //   nwIpv6Address2: 'nwIpv6Address2',
    //   nwMacAddress: 'nwMacAddress',
    //   nwMachineName: 'nwMachineName',
    //   nwOperatingSystem: 'nwOperatingSystem',
    //   nwWirelessFrequency: 'nwWirelessFrequency',
    //   networkSoftware: [],
    //   notes: [],
    //   network: [],
    //   errorRecord: false
    // };
     fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }), 10000);
});
