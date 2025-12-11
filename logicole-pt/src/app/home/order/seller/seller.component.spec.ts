import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {SellerComponent} from './seller.component';
import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {SellerMockService} from './services/seller-mock.service';
import {SellerService} from './services/seller.service';
import {SidePanelService} from '../../../services/side-panel.service';
import {DmlesSimpleTreeService} from '../../../common-components/tree/dmles-simple-tree.service';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {SellerApiService} from './services/seller-api.service';
import {OrganizationService} from '../../organization/services/organization.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {OrderPipesModule} from '../pipes/order-pipes.module';
import {FulfillmentPipesModule} from '../../fulfillment/pipes/fulfillment-pipes.module';
import {LoginServiceMock} from '../../../services/core/login.service.mock';

describe('SellerComponent', () => {
  let component: SellerComponent;
  let fixture: ComponentFixture<SellerComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ PipesModule, FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot(),
        OrderPipesModule, FulfillmentPipesModule],
      declarations: [ SellerComponent ],
      providers: [LoggerService, SellerMockService, SellerService, SellerApiService,
        {provide: LoginService, useClass: LoginServiceMock},
        NotificationService,
        SidePanelService, OrganizationService, DmlesSimpleTreeService, ToastrService, ProfileApiService, FilterOnPipe],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents().then(() => {
        loggerService = TestBed.inject(LoggerService);
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SellerComponent);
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
