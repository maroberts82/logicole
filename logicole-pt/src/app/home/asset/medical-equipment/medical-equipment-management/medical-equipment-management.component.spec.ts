import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentManagementComponent} from './medical-equipment-management.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {InterceptorService} from '../../../../services/interceptor.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {MedicalEquipmentService} from '../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../services/medical-equipment.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StorageService} from '../../../../services/storage.service';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {Transition} from '@uirouter/core';
import {WindowService} from '../../../../services/window.service';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {AssetManagementBulkUpdateService} from '../../asset-management/services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../asset-management/services/asset-management-bulk-update.service.mock';

describe('MedicalEquipmentManagementComponent', () => {
  let component: MedicalEquipmentManagementComponent;
  let fixture: ComponentFixture<MedicalEquipmentManagementComponent>;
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
        MedicalEquipmentManagementComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        CurrencyPipe,
        DatePipe,
        InterceptorService,
        LoggerService,
        StorageService,
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentManagementComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.allMESearchResults = [];
    component.medicalEquipmentService.displayedMESearchResults = [];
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

