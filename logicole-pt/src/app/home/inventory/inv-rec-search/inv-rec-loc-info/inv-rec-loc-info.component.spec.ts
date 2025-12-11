import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {UIRouter} from '@uirouter/core';
import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {InvRecLocInfoComponent} from './inv-rec-loc-info.component';
import {BreadcrumbService} from '../../../../services/breadcrumb.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../pipes/string-array-case-insensitive-sort.pipe';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

/*export class InventoryServiceMock {

  constructor() {
  }

  public getSelectedInventoryRecord(): InvRecord {
    return new InvRecord();
  }

  public setSelectedInventoryRecord(rec: InvRecord): void {
  }

  public getInventoryRecord(id: number): Observable<InvRecord> {
    return of(new InvRecord());
  }
}*/

describe('InvRecLocInfoComponent', () => {
  let component: InvRecLocInfoComponent;
  let fixture: ComponentFixture<InvRecLocInfoComponent>;
  let logger: LoggerService;
  const stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe = new StringArrayCaseInsensitiveSortPipe();
  const testArray = [];

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvRecLocInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        StateNavigationService, BreadcrumbService,
        {
          provide: StateService, useClass: class {
            public mockStateService = new StateService(new UIRouter());
          }
        },
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecLocInfoComponent);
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
