import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {InvLogbaySearchComponent} from './inv-logbay-search.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InvLogbaySearchResultsFilterPipe} from '../pipes/inv-logbay-search-results-filter.pipe';
import {InvExcessOfferApiService} from '../../services/inv-excess-offer-api.service';
import {InvExcessService} from '../../services/inv-excess.service';
import {InvExcessApiService} from '../../services/inv-excess-api.service';
import {InvExcessApiServiceMock} from '../../services/inv-excess-api.service.mock';
import {InvExcessOfferApiServiceMock} from '../../services/inv-excess-offer-api.service.mock';
import {InvExcessServiceMock} from '../../services/inv-excess.service.mock';

describe('InvLogbaySearchComponent', () => {
  let component: InvLogbaySearchComponent;
  let fixture: ComponentFixture<InvLogbaySearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        CommonComponentsModule,
        NavigationTestModule.forRoot(),
        FormsModule,
        PipesModule,
      ],
      declarations: [InvLogbaySearchComponent, InvLogbaySearchResultsFilterPipe],
      providers: [
        LoggerService,
        NotificationService,
        SidePanelService,
        {provide: InvExcessService, useClass: InvExcessServiceMock},
        {provide: InvExcessApiService, useClass: InvExcessApiServiceMock},
        {provide: InvExcessOfferApiService, useClass: InvExcessOfferApiServiceMock}      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvLogbaySearchComponent);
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
