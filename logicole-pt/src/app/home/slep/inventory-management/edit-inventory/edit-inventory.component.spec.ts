import {NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EditInventoryComponent} from './edit-inventory.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepPipesModule} from '../../pipes/slep-pipes.module';
import {EditInventoryStateService} from '../services/edit-inventory-state.service';
import {InventoryManagementStateService} from '../services/inventory-management-state.service';
import {InventoryManagementApiService} from '../services/inventory-management-api.service';
import {ModalModule} from 'ngx-bootstrap/modal';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {InventoryManagementApiMockService} from '../services/inventory-management-api-mock.service';
import {SiteManagementApiService} from '../../site-management/services/site-management-api.service';
import {SiteManagementApiMockService} from '../../site-management/services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {SlepNsnStatusService} from '../../services/slep-nsn-status.service';
import {NsnManagementApiService} from '../../nsn-management/services/nsn-management-api.service';
import {NsnManagementApiMockService} from '../../nsn-management/services/nsn-management-api-mock.service';
import {of} from 'rxjs';
import {PipesModule} from '../../../../pipes/pipes.module';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('EditInventoryComponent', () => {
  let component: EditInventoryComponent;
  let fixture: ComponentFixture<EditInventoryComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ModalModule.forRoot(),
        SlepPipesModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        EditInventoryComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        EditInventoryStateService,
        InventoryManagementStateService,
        LoggerService,
        SlepNsnStatusService,
        {provide: InventoryManagementApiService, useClass: InventoryManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: NsnManagementApiService, useClass: NsnManagementApiMockService},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    const siteManagementApiService = TestBed.inject(SiteManagementApiService);
    spyOn(siteManagementApiService, 'getDoDAACList').and.returnValue(of([]));
    loggerService = TestBed.inject(LoggerService);
  }), 10000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EditInventoryComponent);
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
