import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvLocationItemDetailsComponent} from './inv-location-item-details.component';
import {InventoryService} from '../../services/inventory.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {InventoryApiService} from '../../services/inventory-api.service';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';

describe('InvLocationItemDetailsComponent', () => {
  let component: InvLocationItemDetailsComponent;
  let fixture: ComponentFixture<InvLocationItemDetailsComponent>;
  let logger: LoggerService;
  let inventoryService: InventoryService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvLocationItemDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents().then(() => {
      inventoryService = TestBed.inject(InventoryService);
      spyOn(inventoryService, 'getInventoryRecordAtSelectedLocation').and.returnValue([]);
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvLocationItemDetailsComponent);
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
