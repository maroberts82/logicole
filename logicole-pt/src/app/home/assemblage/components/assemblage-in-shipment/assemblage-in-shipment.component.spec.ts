import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageInShipmentComponent} from './assemblage-in-shipment.component';
import {LoggerService} from '@lc-logger-service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageShipmentApiService} from '../../services/assemblage-shipment-api.service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionService} from '../../../../services/permission.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AllowanceUploadServiceMock} from '../../services/allowance-upload.service.mock';
import {AssemblageShipmentApiServiceMock} from '../../services/assemblage-shipment-api.service.mock';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {AllowanceUploadService} from '../../services/allowance-upload.service';
import {AssemblageInventoryCycleService} from '../../services/assemblage-inventory-cycle.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {AssemblageInventoryCycleServiceMock} from '../../services/assemblage-inventory-cycle.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('AssemblageInShipmentComponent', () => {
  let component: AssemblageInShipmentComponent;
  let fixture: ComponentFixture<AssemblageInShipmentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        HttpClientTestingModule,
        BrowserAnimationsModule
      ],
      declarations: [AssemblageInShipmentComponent],
      providers: [
        LoaderService, LoggerService,
        {provide: AllowanceUploadService, useClass: AllowanceUploadServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageInventoryCycleService, useClass: AssemblageInventoryCycleServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageShipmentApiService, useClass: AssemblageShipmentApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageInShipmentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
