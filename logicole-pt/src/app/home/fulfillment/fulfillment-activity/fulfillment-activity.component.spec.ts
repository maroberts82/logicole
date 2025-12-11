import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {FulfillmentActivityComponent} from './fulfillment-activity.component';
import {FulfillmentActivityService} from './services/fulfillment-activity.service';
import {FulfillmentPipesModule} from '../pipes/fulfillment-pipes.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InventoryService} from '../../inventory/services/inventory.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';


describe('FulfillmentActivityComponent', () => {
  let component: FulfillmentActivityComponent;
  let fixture: ComponentFixture<FulfillmentActivityComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        PipesModule,
        BrowserAnimationsModule,
        FulfillmentPipesModule
      ],
      declarations: [FulfillmentActivityComponent],
      providers: [
        FulfillmentActivityService,
        InventoryService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FulfillmentActivityComponent);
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
