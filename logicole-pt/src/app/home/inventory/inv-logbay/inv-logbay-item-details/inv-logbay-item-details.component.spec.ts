import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {InvLogbayItemDetailsComponent} from './inv-logbay-item-details.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InvExcessOfferApiService} from '../../services/inv-excess-offer-api.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InvExcessService} from '../../services/inv-excess.service';
import {InvExcessApiService} from '../../services/inv-excess-api.service';
import {FileManagerService} from '../../../../services/file-manager.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';
import {InvExcessApiServiceMock} from '../../services/inv-excess-api.service.mock';
import {InvExcessOfferApiServiceMock} from '../../services/inv-excess-offer-api.service.mock';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {InvExcessServiceMock} from '../../services/inv-excess.service.mock';

describe('InvLogbayItemDetailsComponent', () => {
  let component: InvLogbayItemDetailsComponent;
  let fixture: ComponentFixture<InvLogbayItemDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvLogbayItemDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
        FileManagerService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        StateNavigationService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: InvExcessService, useClass: InvExcessServiceMock},
        {provide: InvExcessApiService, useClass: InvExcessApiServiceMock},
        {provide: InvExcessOfferApiService, useClass: InvExcessOfferApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvLogbayItemDetailsComponent);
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
