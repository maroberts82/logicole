import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe, DecimalPipe} from '@angular/common';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../services/medical-equipment.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {AssetService} from '../../../asset-management/services/asset.service';
import {AssetServiceMock} from '../../../asset-management/services/asset.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {MedicalEquipmentLoanDetailsComponent} from './medical-equipment-loan-details.component';
import {Transition} from '@uirouter/core';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {MedicalEquipmentApiServiceMock} from '../../services/medical-equipment-api.service.mock';
import {MedicalEquipmentApiService} from '../../services/medical-equipment-api.service';
import {MedicalEquipmentAssetLoan} from '../../models/medical-equipment-asset-loan.model';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';

describe('MedicalEquipmentLoanDetailsComponent', () => {
  let component: MedicalEquipmentLoanDetailsComponent;
  let fixture: ComponentFixture<MedicalEquipmentLoanDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        MedicalEquipmentLoanDetailsComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        CurrencyPipe,
        DecimalPipe,
        LoggerService,
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: MedicalEquipmentApiService, useClass: MedicalEquipmentApiServiceMock},
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentLoanDetailsComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.selectedMELoan = new MedicalEquipmentAssetLoan();
    component.medicalEquipmentService.selectedMELoan.loanIdentifier = '123';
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
