import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InvExcessService} from '../../services/inv-excess.service';
import {InvExcessRequestComponent} from './inv-excess-request.component';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvExcessApiService} from '../../services/inv-excess-api.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InvExcessOfferApiService} from '../../services/inv-excess-offer-api.service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryService} from '../../services/inventory.service';
import {InvExcessRequestFilterPipe} from '../pipes/inv-excess-request-filter.pipe';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {InvExcessApiServiceMock} from '../../services/inv-excess-api.service.mock';
import {InvExcessOfferApiServiceMock} from '../../services/inv-excess-offer-api.service.mock';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {InvExcessServiceMock} from '../../services/inv-excess.service.mock';

describe('InvExcessRequestComponent', () => {
  let component: InvExcessRequestComponent;
  let fixture: ComponentFixture<InvExcessRequestComponent>;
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
        InvExcessRequestComponent,
        InvExcessRequestFilterPipe,
      ],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        NotificationService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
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
    fixture = TestBed.createComponent(InvExcessRequestComponent);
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
