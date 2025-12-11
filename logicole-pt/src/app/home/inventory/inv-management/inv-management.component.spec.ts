import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {LoggerService, LoginService, MainNavService, NotificationService, ProfileApiService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {InvManagementComponent} from './inv-management.component';
import {InventoryApiService} from '../services/inventory-api.service';
import {InventoryService} from '../services/inventory.service';
import {BusinessIntelligenceService} from '../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../services/business-intelligence-api.service.mock';
import {BusinessIntelligenceServiceMock} from '../../../services/business-intelligence.service.mock';
import {DatePipe} from '@angular/common';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {InventoryApiServiceMock} from '../services/inventory-api.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';

describe('InvManagementComponent', () => {
  let component: InvManagementComponent;
  let fixture: ComponentFixture<InvManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule,
        FormsModule,
        PipesModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvManagementComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        DmlesSimpleTreeService,
        InventoryService,
        { provide: InventoryApiService, useClass: InventoryApiServiceMock},
        MainNavService,
        DatePipe,
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvManagementComponent);
    component = fixture.componentInstance;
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

