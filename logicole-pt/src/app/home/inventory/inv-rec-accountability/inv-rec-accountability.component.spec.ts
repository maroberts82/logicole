import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InventoryService} from '../services/inventory.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {InventoryApiService} from '../services/inventory-api.service';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InventoryApiServiceMock} from '../services/inventory-api.service.mock';
import {InventoryServiceMock} from '../services/inventory.service.mock';
import {InvStratificationRef} from '../models/inv-stratification-ref.model';
import {InvRecAccountabilityComponent} from './inv-rec-accountability.component';
import {SidePanelService} from '../../../services/side-panel.service';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';

describe('InvRecAccountabilityComponent', () => {
  let component: InvRecAccountabilityComponent;
  let fixture: ComponentFixture<InvRecAccountabilityComponent>;
  let logger: LoggerService;
  const stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe = new StringArrayCaseInsensitiveSortPipe();

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        ReactiveFormsModule,
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [InvRecAccountabilityComponent],
      providers: [
        LoggerService,
        NotificationService,
        SidePanelService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecAccountabilityComponent);
    component = fixture.componentInstance;
    component.stratificationRefsWithQuantities = [];
    component.selectedstratificationRefFrom = new InvStratificationRef();
    component.selectedstratificationRefTo = new InvStratificationRef();
    component.stratificationRefsWithQuantities.push(component.selectedstratificationRefFrom);
    component.dataWrapper = new LcDataWrapperComponent(logger, stringArrayCaseInsensitiveSortPipe);
    component.dataWrapper.populateDataList = function (testArray) {};
    component.testingGainRecord = true;
    component.testingLossRecord = true;
    component.testingDestructRecord = true;
    component.testingTransferRecord = true;
    component.testingCustomerReturnRecord = true;
    component.testingCommercialReturnRecord = true;
    fixture.whenStable().then(() => {
      fixture.detectChanges();
    });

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
