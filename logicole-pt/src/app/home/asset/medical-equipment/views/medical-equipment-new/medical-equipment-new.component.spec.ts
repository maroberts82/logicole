import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentNewComponent} from './medical-equipment-new.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../services/medical-equipment.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetService} from '../../../asset-management/services/asset.service';
import {AssetServiceMock} from '../../../asset-management/services/asset.service.mock';
import {CurrencyPipe} from '@angular/common';
import {Asset} from '../../../asset-management/models/asset.model';
import {MedicalEquipmentSystem} from '../../models/medical-equipment-system.model';
import {MedicalEquipmentGeneralInformation} from '../../models/medical-equipment-general-information.model';
import {AssetLocationInformation} from '../../../asset-management/models/asset-location-information.model';
import {CustodianRef} from '../../../custodian/models/custodian-ref.model';
import {AssetManagementBulkUpdateServiceMock} from '../../../asset-management/services/asset-management-bulk-update.service.mock';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';

describe('MedicalEquipmentNewComponent', () => {
  let component: MedicalEquipmentNewComponent;
  let fixture: ComponentFixture<MedicalEquipmentNewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        MedicalEquipmentNewComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentNewComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.selectedEquipment = new Asset();
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.system = new MedicalEquipmentSystem();
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation = new MedicalEquipmentGeneralInformation();
    component.medicalEquipmentService.selectedEquipment.locationInformation = new AssetLocationInformation();
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.custodianRef = new CustodianRef();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
