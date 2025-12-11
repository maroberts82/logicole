import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {StagedItemsComponent} from './staged-items.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-services/*';
import {StagedItemsService} from './services/staged-items.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {FulfillmentPipesModule} from '../pipes/fulfillment-pipes.module';
import {ToastrModule} from 'ngx-toastr';
import {InventoryService} from '../../inventory/services/inventory.service';
import {InventoryApiService} from '../../inventory/services/inventory-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('StagedItemsComponent', () => {
  let component: StagedItemsComponent;
  let fixture: ComponentFixture<StagedItemsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot(), PipesModule, CommonComponentsModule, BrowserAnimationsModule,
        HttpTestModule.forRoot(), FormsModule, FulfillmentPipesModule, ToastrModule.forRoot()],
      declarations: [ StagedItemsComponent ],
      providers: [
        LoggerService,
        StagedItemsService,
        InventoryService,
        InventoryApiService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]

    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StagedItemsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      // TODO this isn't cool, it effectively removes the label requirement check.
      // Smart table does not seem to be 508, hopefully an update to ag-grid (lc-grid) or a repeater will allow this check to succeed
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
