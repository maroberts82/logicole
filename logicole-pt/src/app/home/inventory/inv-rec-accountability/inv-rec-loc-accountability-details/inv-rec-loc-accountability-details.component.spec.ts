import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvRecLocAccountabilityDetailsComponent} from './inv-rec-loc-accountability-details.component';
import {InventoryService} from '../../services/inventory.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {InventoryApiService} from '../../services/inventory-api.service';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InvStratificationRef} from '../../models/inv-stratification-ref.model';

describe('InvRecLocAccountabilityDetailsComponent', () => {
  let component: InvRecLocAccountabilityDetailsComponent;
  let fixture: ComponentFixture<InvRecLocAccountabilityDetailsComponent>;
  let logger: LoggerService;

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
      declarations: [InvRecLocAccountabilityDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecLocAccountabilityDetailsComponent);
    component = fixture.componentInstance;
    component.stratificationRefsWithQuantities = [];
    component.selectedstratificationRefFrom = new InvStratificationRef();
    component.selectedstratificationRefTo = new InvStratificationRef();
    component.stratificationRefsWithQuantities.push(component.selectedstratificationRefFrom);
    component.invItemStorageWrapper.populateDataList = function (testArray) {};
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
