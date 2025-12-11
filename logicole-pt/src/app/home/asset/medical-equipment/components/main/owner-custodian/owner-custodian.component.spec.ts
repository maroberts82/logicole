import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {OwnerCustodianComponent} from './owner-custodian.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../services/medical-equipment.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Asset} from '../../../../asset-management/models/asset.model';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {MedicalEquipmentApiServiceMock} from '../../../services/medical-equipment-api.service.mock';
import {MedicalEquipmentAsset} from '../../../models/medical-equipment-asset.model';
import {AssetApiService} from '../../../../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../../asset-management/services/asset-api.service.mock';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {NomenclatureDetailsService} from '../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {CustodianRef} from '../../../../custodian/models/custodian-ref.model';

describe('OwnerCustodianComponent', () => {
  let component: OwnerCustodianComponent;
  let fixture: ComponentFixture<OwnerCustodianComponent>;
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
        OwnerCustodianComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetService,
        CurrencyPipe,
        DatePipe,
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: MedicalEquipmentApiService, useClass: MedicalEquipmentApiServiceMock},
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OwnerCustodianComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.selectedEquipment = new Asset();
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset = new MedicalEquipmentAsset();
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.equipmentSoftware = [];
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.custodianRef = new CustodianRef();
    component.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.subCustodianRef = new CustodianRef();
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
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});

