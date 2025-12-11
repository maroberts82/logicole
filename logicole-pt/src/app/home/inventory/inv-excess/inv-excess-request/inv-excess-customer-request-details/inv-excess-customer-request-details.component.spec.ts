import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {InvExcessService} from '../../../services/inv-excess.service';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {InvExcessOfferApiService} from '../../../services/inv-excess-offer-api.service';
import {InvExcessApiService} from '../../../services/inv-excess-api.service';
import {InvExcessCustomerRequestDetailsComponent} from './inv-excess-customer-request-details.component';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {InvExcessApiServiceMock} from '../../../services/inv-excess-api.service.mock';
import {InvExcessOfferApiServiceMock} from '../../../services/inv-excess-offer-api.service.mock';
import {InvExcessServiceMock} from '../../../services/inv-excess.service.mock';

describe('InvExcessCustomerRequestDetailsComponent', () => {
  let component: InvExcessCustomerRequestDetailsComponent;
  let fixture: ComponentFixture<InvExcessCustomerRequestDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvExcessCustomerRequestDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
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
    fixture = TestBed.createComponent(InvExcessCustomerRequestDetailsComponent);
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
