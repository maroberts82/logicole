import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvStorageLocationInfoComponent} from './inv-storage-location-info.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';
import {OrganizationService} from '../../../organization/services/organization.service';
import {OrganizationServiceMock} from '../../../organization/services/organization.service.mock';
import {LocationService} from '../../services/location.service';
import {LocationServiceMock} from '../../services/location.service.mock';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';

describe('InvStorageLocationInfoComponent', () => {
  let component: InvStorageLocationInfoComponent;
  let fixture: ComponentFixture<InvStorageLocationInfoComponent>;
  let logger: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvStorageLocationInfoComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: LocationService, useClass: LocationServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock}

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents().then(() => {
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvStorageLocationInfoComponent);
    component = fixture.componentInstance;
    component.locationService.selectedStorageLocation = new InventoryStorageLocation();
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
