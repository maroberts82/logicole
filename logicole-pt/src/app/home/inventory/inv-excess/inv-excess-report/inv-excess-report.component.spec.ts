import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService, NotificationService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InvExcessService} from '../../services/inv-excess.service';
import {InvExcessReportComponent} from './inv-excess-report.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvExcessApiService} from '../../services/inv-excess-api.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {InvPotentialExcessFilterPipe} from '../pipes/inv-potential-excess-filter.pipe';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InvExcessOfferApiService} from '../../services/inv-excess-offer-api.service';
import {InvExcessApiServiceMock} from '../../services/inv-excess-api.service.mock';
import {InvExcessOfferApiServiceMock} from '../../services/inv-excess-offer-api.service.mock';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {InvExcessServiceMock} from '../../services/inv-excess.service.mock';

describe('InvExcessReportComponent', () => {
  let component: InvExcessReportComponent;
  let fixture: ComponentFixture<InvExcessReportComponent>;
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
        InvExcessReportComponent,
        InvPotentialExcessFilterPipe,
      ],
      providers: [
        LoggerService,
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
    fixture = TestBed.createComponent(InvExcessReportComponent);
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
