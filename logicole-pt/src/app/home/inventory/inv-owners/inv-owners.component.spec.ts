import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InvOwnersComponent} from './inv-owners.component';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InventoryApiService} from '../services/inventory-api.service';
import {InventoryService} from '../services/inventory.service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {InvOwnersFilterPipe} from './pipes/inv-owners-filter.pipe';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {UtilService} from '../../../services/util.service';
import {InventoryServiceMock} from '../services/inventory.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {InventoryApiServiceMock} from '../services/inventory-api.service.mock';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {LoginServiceMock} from '../../../services/core/login.service.mock';

describe('InvOwnersComponent', () => {
  let component: InvOwnersComponent;
  let fixture: ComponentFixture<InvOwnersComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        BrowserAnimationsModule,
        PipesModule,
      ],
      declarations: [
        InvOwnersComponent,
        InvOwnersFilterPipe,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvOwnersComponent);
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
          logger.error(`${error}`);
        });
    }));
  });

});
