import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EquipmentAttachmentsComponent} from './equipment-attachments.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../services/medical-equipment.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {MedicalEquipmentApiServiceMock} from '../../services/medical-equipment-api.service.mock';
import {MedicalEquipmentApiService} from '../../services/medical-equipment-api.service';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {Asset} from '../../../asset-management/models/asset.model';

describe('EquipmentAttachmentsComponent', () => {
  let component: EquipmentAttachmentsComponent;
  let fixture: ComponentFixture<EquipmentAttachmentsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        EquipmentAttachmentsComponent,
        LcElementCheckerDirective,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        CurrencyPipe,
        DatePipe,
        LoggerService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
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
    fixture = TestBed.createComponent(EquipmentAttachmentsComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.selectedEquipment = new Asset();
    component.attachments = [];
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

