import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {InvShippingComponent} from './inv-shipping.component';
import {InvShippingService} from './services/inv-shipping.service';
import {InvShippingApiService} from './services/inv-shipping-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvShipmentFilterPipe} from './pipes/inv-shipment-filter.pipe';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';

describe('InvShippingComponent', () => {
  let component: InvShippingComponent;
  let fixture: ComponentFixture<InvShippingComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        PipesModule,
      ],
      declarations: [
        InvShippingComponent,
        InvShipmentFilterPipe
      ],
      providers: [
        LoggerService,
        NotificationService,
        InvShippingService,
        InvShippingApiService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvShippingComponent);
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
