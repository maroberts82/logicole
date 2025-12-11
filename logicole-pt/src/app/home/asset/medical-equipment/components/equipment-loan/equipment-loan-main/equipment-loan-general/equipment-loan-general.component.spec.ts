import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentLoanGeneralComponent} from './equipment-loan-general.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../../directives/lc-element-checker.directive';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {InterceptorService} from '../../../../../../../services/interceptor.service';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../../services/medical-equipment.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {MedicalEquipmentApiService} from '../../../../services/medical-equipment-api.service';
import {MedicalEquipmentApiServiceMock} from '../../../../services/medical-equipment-api.service.mock';
import {MedicalEquipmentAssetLoan} from '../../../../models/medical-equipment-asset-loan.model';
import {MedicalEquipmentAssetLoanFromInformation} from '../../../../models/medical-equipment-asset-loan-from-information.model';
import {MedicalEquipmentAssetLoanToInformation} from '../../../../models/medical-equipment-asset-loan-to-information.model';

describe('EquipmentLoanGeneralComponent', () => {
  let component: EquipmentLoanGeneralComponent;
  let fixture: ComponentFixture<EquipmentLoanGeneralComponent>;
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
        EquipmentLoanGeneralComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        CurrencyPipe,
        DatePipe,
        InterceptorService,
        LoggerService,
        {provide: MedicalEquipmentApiService, useClass: MedicalEquipmentApiServiceMock},
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentLoanGeneralComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.selectedMELoan = new MedicalEquipmentAssetLoan();
    component.medicalEquipmentService.selectedMELoan.loanIdentifier = '123';
    component.medicalEquipmentService.selectedMELoan.loanFromInformation = new MedicalEquipmentAssetLoanFromInformation();
    component.medicalEquipmentService.selectedMELoan.loanToInformation = new MedicalEquipmentAssetLoanToInformation();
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
