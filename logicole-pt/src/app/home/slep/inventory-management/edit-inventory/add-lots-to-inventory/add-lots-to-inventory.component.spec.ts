import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AddLotsToInventoryComponent} from './add-lots-to-inventory.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {EditInventoryStateService} from '../../services/edit-inventory-state.service';
import {FormsModule} from '@angular/forms';
import {InventoryManagementApiService} from '../../services/inventory-management-api.service';
import {SlepApiService} from '../../../services/slep-api.service';
import {SlepApiMockService} from '../../../services/slep-api-mock.service';
import {InventoryManagementApiMockService} from '../../services/inventory-management-api-mock.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NsnManagementApiService} from '../../../nsn-management/services/nsn-management-api.service';
import {NsnManagementApiMockService} from '../../../nsn-management/services/nsn-management-api-mock.service';
import {SlepNsnStatusService} from '../../../services/slep-nsn-status.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UIRouterModule} from '@uirouter/angular';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {EditInventoryStateServiceMock} from '../../services/edit-inventory-state.service.mock';

describe('AddLotsToInventoryComponent', () => {
  let component: AddLotsToInventoryComponent;
  let fixture: ComponentFixture<AddLotsToInventoryComponent>;
  let loggerService: LoggerService;
  let editInventoryStateService: EditInventoryStateService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot(),
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        UIRouterModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        AddLotsToInventoryComponent
      ],
      providers: [
        {provide: EditInventoryStateService, useClass: EditInventoryStateServiceMock},
        LoggerService,
        SlepNsnStatusService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: InventoryManagementApiService, useClass: InventoryManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: NsnManagementApiService, useClass: NsnManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents().then(() => {
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddLotsToInventoryComponent);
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
