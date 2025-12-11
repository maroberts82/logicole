import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {OrderDetailComponent} from './order-detail.component';
import {PipesModule} from '../../../../pipes/pipes.module';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {BreadcrumbService} from '../../../../services/breadcrumb.service';
import {ViewOrdersService} from '../services/vieworders.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {CommonModule, CurrencyPipe} from '@angular/common';
import {ViewOrderApiService} from '../services/view-order-api.service';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../services/util.service';
import {VieworderServiceMock} from '../services/vieworder.service.mock';
import {Transition} from '@uirouter/core';


describe('OrderDetailComponent', () => {
  let component: OrderDetailComponent;
  let fixture: ComponentFixture<OrderDetailComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule, CommonModule, CommonComponentsModule,
        BrowserAnimationsModule,
        NavigationTestModule.forRoot(), HttpTestModule.forRoot(), ToastrModule.forRoot()],
      providers: [LoggerService,
        {provide: ViewOrdersService, useClass: VieworderServiceMock},
        StateNavigationService, BreadcrumbService,
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        ViewOrderApiService, UtilService, CurrencyPipe],
      declarations: [OrderDetailComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrderDetailComponent);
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
