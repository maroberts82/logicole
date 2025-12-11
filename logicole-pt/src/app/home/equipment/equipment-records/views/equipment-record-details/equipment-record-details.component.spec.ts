import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentRecordDetailsComponent} from './equipment-record-details.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {CommonModule, CurrencyPipe, DecimalPipe} from '@angular/common';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {EquipmentRecordSearchService} from '../../services/equipment-record-search.service';
import {EquipmentRecordService} from '../../services/equipment-record.service';
import {EquipmentRecordSearchServiceMock} from '../../services/equipment-record-search.service.mock';

describe('EquipmentRecordDetailsComponent', () => {
  let component: EquipmentRecordDetailsComponent;
  let fixture: ComponentFixture<EquipmentRecordDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonModule,
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [EquipmentRecordDetailsComponent],
      providers: [LoggerService, CurrencyPipe, DecimalPipe, NotificationService, ToastrService,
        {provide: EquipmentRecordSearchService, useClass: EquipmentRecordSearchServiceMock},
        EquipmentRecordService],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentRecordDetailsComponent);
    component = fixture.componentInstance;
    const equipmentRecordService = TestBed.inject(EquipmentRecordSearchService);
    // const record = {
    //   'meId': 31204,
    //   'assmDescrDetail': '',
    //     'acquisitionDate': '2013-03-14 13:25:06',
    //     'itemSerial': 77173,
    //     'nameplateModel': '45NTO',
    //     'accessControlNumber': '13-0058',
    //     'nsn': '',
    //     'deviceClassText': 'MONITORING SYSTEMS, PHYSIOLOGIC',
    //     'manufacturer': 'WELCH ALLYN',
    //     'meEcnId': '025107',
    //     'ehrIndicator': 'N',
    //     'federalSupplyClass': '6515',
    //     'longItemDescription': 'MONITOR VITAL SIGN ADULT/PEDIATRIC',
    //     'networkConnected': 'N',
    //     'meId': 31204,
    //     'acquisitionCost': 2532.31,
    //     'supplierName': 'OWENS & MINOR',
    //     'productSeqId': 592501,
    //     'networkConnectionType': '',
    //     'shortItemDescription': 'MONITOR VITAL SIGN ADULT/PEDIATRIC LCD C',
    //     'productMatch': 'N',
    //     'equipmentRequestId': '',
    //     'sosTypeCode': 'DPV',
    //     'deviceCode': '12647',
    //     'deviceText': 'MONITORING SYSTEM, PHYSIOLOGIC, ACUTE CARE',
    //     'equipmentManufacturer': 'WELCH ALLYN INC',
    //     'itemId': '651501C707730',
    //     'deviceClassCode': '12636',
    //     'commonModel': 'SPOT VITAL SIGNS',
    //     'commodityClass': 'EQUIPMENT_ROOT-EXPENSE MEDICAL',
    //   'notes': [],
    //   'acquisitionDate': '03/14/2013  13:25:06',
    //     'eqptInvReasonTx': 'ROUTINE',
    //     'equipmentReturnDate': '',
    //     'pltPermntLocTx': 'BLDG 707 RM 115',
    //     'building': '',
    //     'room': '',
    //     'locID': '',
    //     'onlnEquipLoanDt': '',
    //     'eqpmtInvMthdTx': 'WORK ORDER',
    //   'assmNumDetail': '',
    //   'siteDodaac': 'W33DME',
    //   'acquisitionCost': 2532.31,
    //   'meEcnId': '025107',
    //   'deleteInd': 'N',
    //   'mtfOrgNM': 'WINN AHC, FT STEWART, GA',
    //   'deviceText': 'MONITORING SYSTEM, PHYSIOLOGIC, ACUTE CARE',
    //   'orgID': 'YMEMML',
    //   'meMfgSerialId': '20130201211',
    //   'eiMaintReqrCd': 'Y',
    //   'mtfOrgID': 'W33DME',
    //   'nameplateModel': '45NTO',
    //   'custodianName': 'WASHINGTON, GILLESPIE',
    //   'itemId': '651501C707730',
    //   'eiAccntblCd': 'Y',
    //   'eqpmtOwnerTypCd': 1,
    //   'custOrgNM': 'MULTI D TEAM WINN - BEHAVIOR HEALTH',
    //     'operationalStatus': '',
    //     'meId': 31204,
    //     'contractorNm': '',
    //     'unschedTeamOrgNm': 'IN HOUSE TEAM',
    //     'workOrderCount': 0,
    //     'meEcnId': '025107',
    //     'deviceCode': '12647',
    //     'schedFactorTx': 'CONTRACTOR',
    //     'mpId': 505,
    //     'procedureId': 'C00005',
    //     'maintAssmntTyTx': 'FAIR',
    //     'ert_readiness_cd_and_text': ' - ',
    //     'mrlc': 2755.91,
    //     'otherGovtMaintSrc': '',
    //     'mel': 1089.24,
    //     'rltDescTx': 'LOW RISK',
    //     'maintActivityOrgNm': 'BIOMEDICAL EQUIP REPAIR FORT STEWART',
    //     'localProcedureId': '',
    //     'eiTmdeInd': 'N',
    //     'schedTeamOrgNm': 'IN HOUSE TEAM',
    //     'operationalStatusTx': ' IN USE '
    // };
    // spyOn(equipmentRecordService, 'getEquipmentRecord').and.returnValue(of(record));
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
