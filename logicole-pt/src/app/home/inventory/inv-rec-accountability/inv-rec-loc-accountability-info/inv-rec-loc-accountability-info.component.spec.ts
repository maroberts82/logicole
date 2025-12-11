import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {UIRouter} from '@uirouter/core';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {InvRecLocAccountabilityInfoComponent} from './inv-rec-loc-accountability-info.component';
import {BreadcrumbService} from '../../../../services/breadcrumb.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../pipes/string-array-case-insensitive-sort.pipe';
import {InventoryServiceMock} from '../../services/inventory.service.mock';

describe('InvRecLocInfoComponent', () => {
  let component: InvRecLocAccountabilityInfoComponent;
  let fixture: ComponentFixture<InvRecLocAccountabilityInfoComponent>;
  let logger: LoggerService;
  const stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe = new StringArrayCaseInsensitiveSortPipe();
  const testArray = [];

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvRecLocAccountabilityInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        StateNavigationService, BreadcrumbService,
        {
          provide: StateService, useClass: class {
            public mockStateService = new StateService(new UIRouter());
          }
        },
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecLocAccountabilityInfoComponent);
    component = fixture.componentInstance;
    component.inventoryService.selectedInventoryRecord = new InvRecord();
    component.itemLocationsDataWrapper = new LcDataWrapperComponent(logger, stringArrayCaseInsensitiveSortPipe);
    component.itemLocationsDataWrapper.populateDataList = function (array) {
    };
    component.itemLocationsDataWrapper.recordCount = 10;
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
